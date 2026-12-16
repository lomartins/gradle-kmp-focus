package dev.luisamartins.focus.graph

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProjectGraphTest {

    private fun graph(vararg rows: String): ProjectGraph =
        ProjectGraph.parse(rows.joinToString("\n"), "test-graph")

    private fun row(
        path: String,
        dir: String = path.removePrefix(":").replace("-", "/"),
        kind: String = "api",
        platforms: String = "jvm,js",
        feature: String = "f",
        edges: String = "",
    ): String = listOf(path, dir, kind, platforms, feature, edges).joinToString("\t")

    private val sample = graph(
        row(":platform-core", dir = "platform/core", kind = "platform", feature = "platform"),
        row(":platform", dir = "platform", kind = "platform", feature = "platform", edges = "api@:platform-core"),
        row(":a-api", dir = "features/a/api", kind = "api", feature = "a", edges = "api@:platform"),
        row(":a-impl", dir = "features/a/impl", kind = "impl", feature = "a", edges = "api@:a-api"),
        row(":a-test", dir = "features/a/test", kind = "test", feature = "a",
            edges = "testImplementation@:a-impl"),
        row(":a-sample", dir = "features/a/sample", kind = "sample", feature = "a",
            edges = "implementation@:a-impl"),
        row(":b-api", dir = "features/b/api", kind = "api", feature = "b", edges = "api@:platform"),
        row(":b-impl", dir = "features/b/impl", kind = "impl", feature = "b",
            edges = "api@:b-api,implementation@:a-api"),
    )

    private fun request(selectors: String?, scopes: String? = null) = FocusRequest(
        selectors = FocusInput.splitSelectors(selectors),
        kinds = FocusInput.splitKinds(scopes),
        source = "test",
    )

    @Test
    fun parsesEveryColumn() {
        val node = sample.byPath.getValue(":b-impl")
        assertEquals("features/b/impl", node.relativeDir)
        assertEquals(ModuleKind.IMPL, node.kind)
        assertEquals("b", node.feature)
        assertEquals(setOf(Platform.JVM, Platform.JS), node.platforms)
        assertEquals(
            listOf(
                ProjectEdge(DependencyScope.API, ":b-api"),
                ProjectEdge(DependencyScope.IMPLEMENTATION, ":a-api"),
            ),
            node.edges,
        )
    }

    @Test
    fun ignoresCommentsAndBlankLines() {
        val parsed = graph("# a comment", "", row(":only", dir = "only"))
        assertEquals(1, parsed.nodes.size)
    }

    @Test
    fun rejectsWrongColumnCount() {
        val error = assertFailsWith<GraphException> { graph(":x\tx\tapi\tjvm\tf") }
        assertContains(error.message!!, "expected 6 tab separated columns")
    }

    @Test
    fun rejectsPathWithoutColonPrefix() {
        val error = assertFailsWith<GraphException> { graph(row("broken", dir = "broken")) }
        assertContains(error.message!!, "must start with ':'")
    }

    @Test
    fun rejectsEscapingProjectDir() {
        val error = assertFailsWith<GraphException> { graph(row(":x", dir = "../outside")) }
        assertContains(error.message!!, "relative path inside the repository")
    }

    @Test
    fun rejectsUnknownKindPlatformAndScope() {
        assertContains(
            assertFailsWith<GraphException> { graph(row(":x", dir = "x", kind = "widget")) }.message!!,
            "unknown module kind 'widget'",
        )
        assertContains(
            assertFailsWith<GraphException> { graph(row(":x", dir = "x", platforms = "wasm")) }.message!!,
            "unknown platform 'wasm'",
        )
        assertContains(
            assertFailsWith<GraphException> {
                graph(row(":x", dir = "x"), row(":y", dir = "y", edges = "runtimeOnly@:x"))
            }.message!!,
            "unknown dependency scope 'runtimeOnly'",
        )
    }

    @Test
    fun rejectsMalformedEdge() {
        val error = assertFailsWith<GraphException> { graph(row(":x", dir = "x", edges = "api:y")) }
        assertContains(error.message!!, "malformed edge")
    }

    @Test
    fun rejectsEmptyGraph() {
        assertContains(assertFailsWith<GraphException> { graph("# nothing") }.message!!, "graph is empty")
    }

    @Test
    fun validateRejectsDuplicatePath() {
        val parsed = graph(row(":x", dir = "x1"), row(":x", dir = "x2"))
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "duplicate project paths")
    }

    @Test
    fun validateRejectsSharedDirectory() {
        val parsed = graph(row(":x", dir = "same"), row(":y", dir = "same"))
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "share a directory")
    }

    @Test
    fun validateRejectsDanglingEdge() {
        val parsed = graph(row(":x", dir = "x", edges = "api@:ghost"))
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "unknown project :ghost")
    }

    @Test
    fun validateRejectsSelfEdge() {
        val parsed = graph(row(":x", dir = "x", edges = "api@:x"))
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "depends on itself")
    }

    @Test
    fun validateRejectsAndroidDependingOnNonAndroid() {
        val parsed = graph(
            row(":lib", dir = "lib"),
            row(":app", dir = "app", platforms = "jvm,js,android", edges = "api@:lib"),
        )
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "targets android")
    }

    @Test
    fun detectsTwoNodeCycle() {
        val parsed = graph(
            row(":x", dir = "x", edges = "api@:y"),
            row(":y", dir = "y", edges = "api@:x"),
        )
        val cycle = parsed.detectCycle()
        assertTrue(cycle != null && cycle.size >= 3, "expected a cycle, got " + cycle)
        assertContains(assertFailsWith<GraphException> { parsed.validate() }.message!!, "dependency cycle")
    }

    @Test
    fun detectsLongCycle() {
        val rows = (0 until 50).map { index ->
            row(":n$index", dir = "n$index", edges = "api@:n" + ((index + 1) % 50))
        }
        val parsed = graph(*rows.toTypedArray())
        assertTrue(parsed.detectCycle() != null)
    }

    @Test
    fun acyclicGraphHasNoCycle() {
        assertNull(sample.detectCycle())
        sample.validate()
    }

    @Test
    fun closurePullsTransitiveCrossFeatureDependencies() {
        val resolved = sample.resolve(request("b")).projects.map { it.path }
        assertEquals(
            listOf(":a-api", ":b-api", ":b-impl", ":platform", ":platform-core"),
            resolved,
        )
    }

    @Test
    fun fullBuildIncludesEverything() {
        val resolution = sample.resolve(request(null))
        assertEquals("full", resolution.mode)
        assertEquals(sample.nodes.size, resolution.projects.size)
    }

    @Test
    fun scopesNarrowFeatureSelectors() {
        val resolved = sample.resolve(request("a", scopes = "api,impl")).projects.map { it.path }
        assertEquals(listOf(":a-api", ":a-impl", ":platform", ":platform-core"), resolved)
        assertTrue(resolved.none { it == ":a-sample" || it == ":a-test" })
    }

    @Test
    fun kindSuffixSelectorSelectsOneModule() {
        val resolution = sample.resolve(request("a:sample"))
        assertEquals(listOf(":a-sample"), resolution.requested.map { it.path })
        assertContains(resolution.projects.map { it.path }, ":a-impl")
    }

    @Test
    fun exactProjectPathSelectorWorks() {
        assertEquals(
            listOf(":platform-core"),
            sample.resolve(request(":platform-core")).projects.map { it.path },
        )
    }

    @Test
    fun multipleSelectorsAreUnioned() {
        val resolved = sample.resolve(request("a:api,b:api")).projects.map { it.path }
        assertEquals(listOf(":a-api", ":b-api", ":platform", ":platform-core"), resolved)
    }

    @Test
    fun unknownSelectorFailsClosedWithSuggestion() {
        val error = assertFailsWith<FocusSelectionException> { sample.resolve(request("feature-a")) }
        assertContains(error.message!!, "unknown selector 'feature-a'")
        assertContains(error.message!!, "did you mean")
    }

    @Test
    fun unknownProjectPathFailsClosed() {
        assertContains(
            assertFailsWith<FocusSelectionException> { sample.resolve(request(":nope")) }.message!!,
            "unknown selector ':nope'",
        )
    }

    @Test
    fun malformedSelectorFailsClosed() {
        assertContains(
            assertFailsWith<FocusSelectionException> { sample.resolve(request("a:impl:extra")) }.message!!,
            "malformed selector",
        )
        assertContains(
            assertFailsWith<FocusSelectionException> { sample.resolve(request("a:")) }.message!!,
            "malformed selector",
        )
    }

    @Test
    fun unknownKindInSelectorFailsClosed() {
        assertContains(
            assertFailsWith<FocusSelectionException> { sample.resolve(request("a:widget")) }.message!!,
            "unknown module kind 'widget'",
        )
    }

    @Test
    fun selectorMatchingNoKindFailsClosed() {
        assertContains(
            assertFailsWith<FocusSelectionException> {
                sample.resolve(request("platform", scopes = "sample"))
            }.message!!,
            "no module of kind",
        )
    }

    @Test
    fun allSelectorIsExplicitFullBuild() {
        assertEquals(sample.nodes.size, sample.resolve(request("all")).projects.size)
    }

    @Test
    fun serializeRoundTrips() {
        val reparsed = ProjectGraph.parse(sample.serialize(), "round-trip")
        assertEquals(sample.nodes.sortedBy { it.path }, reparsed.nodes.sortedBy { it.path })
    }

    @Test
    fun selectorSplittingIsTolerantButNotSilent() {
        assertEquals(listOf("a", "b"), FocusInput.splitSelectors(" a , b "))
        assertEquals(emptyList<String>(), FocusInput.splitSelectors("   "))
        assertContains(
            assertFailsWith<FocusSelectionException> { FocusInput.splitSelectors("a,,b") }.message!!,
            "empty entry",
        )
    }

    @Test
    fun scopesWithoutSelectionFailClosed() {
        val root = Files.createTempDirectory("focus-input").toFile()
        val error = assertFailsWith<FocusSelectionException> {
            FocusInput.request(
                rootDir = root,
                gradleProperty = { key -> if (key == FocusInput.SCOPES_PROPERTY) "api" else null },
                environment = { null },
            )
        }
        assertContains(error.message!!, "without a focus selection")
    }

    @Test
    fun propertyBeatsEnvironmentBeatsLocalFile() {
        val root = Files.createTempDirectory("focus-input").toFile()
        File(root, FocusInput.LOCAL_FILE).writeText("focus=from-file\n")

        val fromFile = FocusInput.request(root, { null }, { null })
        assertEquals(listOf("from-file"), fromFile.selectors)
        assertEquals(FocusInput.LOCAL_FILE, fromFile.source)

        val fromEnv = FocusInput.request(
            root,
            { null },
            { key -> if (key == FocusInput.ENVIRONMENT) "from-env" else null },
        )
        assertEquals(listOf("from-env"), fromEnv.selectors)

        val fromProperty = FocusInput.request(
            root,
            { key -> if (key == FocusInput.PROPERTY) "from-property" else null },
            { key -> if (key == FocusInput.ENVIRONMENT) "from-env" else null },
        )
        assertEquals(listOf("from-property"), fromProperty.selectors)
        assertEquals("-Pfocus", fromProperty.source)
    }

    @Test
    fun blankSelectionIsAFullBuildNotAnError() {
        val root = Files.createTempDirectory("focus-input").toFile()
        val request = FocusInput.request(root, { "" }, { null })
        assertTrue(request.isFull)
    }
}
