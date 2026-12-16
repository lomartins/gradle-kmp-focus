package dev.luisamartins.focus.graph

import java.io.File

/**
 * Thrown when the checked-in project graph file cannot be parsed or is internally inconsistent.
 * The build fails closed: a broken graph never silently degrades into "build everything".
 */
class GraphException(message: String) : RuntimeException(message)

/** Thrown when a `-Pfocus=...` selection cannot be resolved against the graph. */
class FocusSelectionException(message: String) : RuntimeException(message)

enum class ModuleKind(val id: String) {
    API("api"),
    IMPL("impl"),
    TEST("test"),
    SAMPLE("sample"),
    PLATFORM("platform"),
    APP("app");

    companion object {
        val ids: List<String> get() = values().map { it.id }

        fun from(id: String): ModuleKind = values().firstOrNull { it.id == id }
            ?: throw GraphException("unknown module kind '" + id + "' (expected one of " + ids.joinToString(", ") + ")")
    }
}

enum class Platform(val id: String) {
    JVM("jvm"),
    JS("js"),
    ANDROID("android");

    companion object {
        val ids: List<String> get() = values().map { it.id }

        fun from(id: String): Platform = values().firstOrNull { it.id == id }
            ?: throw GraphException("unknown platform '" + id + "' (expected one of " + ids.joinToString(", ") + ")")
    }
}

/**
 * Dependency scope of an edge. The module plugin maps it onto a Kotlin source-set dependency
 * function, so the graph file is the single source for both `settings.include(...)` and the
 * `dependencies { }` block of every module.
 */
enum class DependencyScope(val id: String) {
    API("api"),
    IMPLEMENTATION("implementation"),
    TEST_IMPLEMENTATION("testImplementation");

    companion object {
        val ids: List<String> get() = values().map { it.id }

        fun from(id: String): DependencyScope = values().firstOrNull { it.id == id }
            ?: throw GraphException("unknown dependency scope '" + id + "' (expected one of " + ids.joinToString(", ") + ")")
    }
}

data class ProjectEdge(val scope: DependencyScope, val target: String) {
    fun serialize(): String = scope.id + "@" + target
}

data class ProjectNode(
    val path: String,
    val relativeDir: String,
    val kind: ModuleKind,
    val feature: String,
    val platforms: Set<Platform>,
    val edges: List<ProjectEdge>,
)

data class FocusRequest(
    val selectors: List<String>,
    val kinds: Set<ModuleKind>,
    val source: String,
) {
    val isFull: Boolean get() = selectors.isEmpty()
}

data class FocusResolution(
    val request: FocusRequest,
    /** Projects explicitly named by the selectors, before transitive closure. */
    val requested: List<ProjectNode>,
    /** Projects that will be included in `settings`, in deterministic order. */
    val projects: List<ProjectNode>,
) {
    val mode: String get() = if (request.isFull) "full" else "focused"
}

/**
 * The checked-in project graph.
 *
 * Format of `graph/graph.tsv`: one record per line, `#` comments and blank lines ignored,
 * six tab-separated columns:
 *
 *     projectPath <TAB> projectDir <TAB> kind <TAB> platforms <TAB> feature <TAB> edges
 *
 * `platforms` is a comma separated subset of `jvm,js,android`; `edges` is a comma separated list of
 * `scope@projectPath` entries and may be empty.
 */
class ProjectGraph private constructor(val nodes: List<ProjectNode>, val origin: String) {

    val byPath: Map<String, ProjectNode> = nodes.associateBy { it.path }

    val features: List<String> = nodes.map { it.feature }.distinct().sorted()

    private val byFeature: Map<String, List<ProjectNode>> = nodes.groupBy { it.feature }

    /** Fails closed on duplicate paths, dangling edges, self edges, cycles and broken Android closure. */
    fun validate() {
        val duplicates = nodes.groupBy { it.path }.filterValues { it.size > 1 }.keys
        if (duplicates.isNotEmpty()) {
            throw GraphException(origin + ": duplicate project paths: " + duplicates.sorted().joinToString(", "))
        }
        val duplicateDirs = nodes.groupBy { it.relativeDir }.filterValues { it.size > 1 }
        if (duplicateDirs.isNotEmpty()) {
            val detail = duplicateDirs.entries.sortedBy { it.key }
                .joinToString("; ") { entry -> entry.key + " -> " + entry.value.map { it.path }.sorted() }
            throw GraphException(origin + ": two projects share a directory: " + detail)
        }
        nodes.forEach { node ->
            node.edges.forEach { edge ->
                if (edge.target == node.path) {
                    throw GraphException(origin + ": " + node.path + " depends on itself")
                }
                val target = byPath[edge.target]
                    ?: throw GraphException(origin + ": " + node.path + " depends on unknown project " + edge.target)
                if (Platform.ANDROID in node.platforms && Platform.ANDROID !in target.platforms) {
                    throw GraphException(
                        origin + ": " + node.path + " targets android but its dependency " + target.path +
                            " does not (platforms=" + target.platforms.map { it.id }.sorted() + ")"
                    )
                }
            }
        }
        val cycle = detectCycle()
        if (cycle != null) {
            throw GraphException(origin + ": dependency cycle: " + cycle.joinToString(" -> "))
        }
    }

    /** Returns one cycle as a path, or null when the graph is acyclic. Iterative DFS, no recursion limit. */
    fun detectCycle(): List<String>? {
        val white = 0
        val grey = 1
        val black = 2
        val colour = HashMap<String, Int>(nodes.size)
        nodes.forEach { colour[it.path] = white }
        for (start in nodes.map { it.path }.sorted()) {
            if (colour[start] != white) continue
            val stack = ArrayDeque<Pair<String, Iterator<String>>>()
            colour[start] = grey
            stack.addLast(start to targetsOf(start).iterator())
            while (stack.isNotEmpty()) {
                val frame = stack.last()
                val iterator = frame.second
                if (iterator.hasNext()) {
                    val next = iterator.next()
                    val state = colour[next]
                    if (state == grey) {
                        val chain = stack.map { it.first }
                        val from = chain.indexOf(next).coerceAtLeast(0)
                        return chain.subList(from, chain.size) + next
                    } else if (state == white) {
                        colour[next] = grey
                        stack.addLast(next to targetsOf(next).iterator())
                    }
                } else {
                    colour[frame.first] = black
                    stack.removeLast()
                }
            }
        }
        return null
    }

    private fun targetsOf(path: String): List<String> =
        byPath[path]?.edges?.map { it.target }?.sorted().orEmpty()

    /** Transitive dependency closure of [roots], including the roots themselves. */
    fun closure(roots: Collection<String>): List<ProjectNode> {
        val seen = LinkedHashSet<String>()
        val queue = ArrayDeque(roots.sorted())
        while (queue.isNotEmpty()) {
            val path = queue.removeFirst()
            if (!seen.add(path)) continue
            val node = byPath[path] ?: throw GraphException(origin + ": unknown project " + path)
            node.edges.map { it.target }.sorted().forEach { if (it !in seen) queue.addLast(it) }
        }
        return seen.map { byPath.getValue(it) }.sortedBy { it.path }
    }

    fun resolve(request: FocusRequest): FocusResolution {
        if (request.isFull) {
            val all = nodes.sortedBy { it.path }
            return FocusResolution(request, all, all)
        }
        val requested = LinkedHashSet<String>()
        request.selectors.forEach { selector -> requested.addAll(expand(selector, request.kinds)) }
        val closure = closure(requested)
        return FocusResolution(
            request = request,
            requested = requested.sorted().map { byPath.getValue(it) },
            projects = closure,
        )
    }

    private fun expand(selector: String, kinds: Set<ModuleKind>): List<String> {
        if (selector.isBlank()) {
            throw FocusSelectionException(
                "focus: empty selector; use -Pfocus=<feature>[:<kind>] or a full project path"
            )
        }
        if (selector == "all") return nodes.map { it.path }.sorted()
        if (selector.startsWith(":")) {
            val node = byPath[selector] ?: throw FocusSelectionException(unknownMessage(selector))
            return listOf(node.path)
        }
        val feature: String
        val kindFilter: Set<ModuleKind>
        if (selector.contains(":")) {
            val parts = selector.split(":")
            if (parts.size != 2 || parts.any { it.isBlank() }) {
                throw FocusSelectionException(
                    "focus: malformed selector '" + selector +
                        "'; expected '<feature>', '<feature>:<kind>' or ':project:path'"
                )
            }
            feature = parts[0]
            val kind = ModuleKind.values().firstOrNull { it.id == parts[1] }
                ?: throw FocusSelectionException(
                    "focus: unknown module kind '" + parts[1] + "' in selector '" + selector +
                        "' (known kinds: " + ModuleKind.ids.joinToString(", ") + ")"
                )
            kindFilter = setOf(kind)
        } else {
            feature = selector
            kindFilter = kinds
        }
        val candidates = byFeature[feature] ?: throw FocusSelectionException(unknownMessage(selector))
        val filtered = candidates.filter { kindFilter.isEmpty() || it.kind in kindFilter }
        if (filtered.isEmpty()) {
            throw FocusSelectionException(
                "focus: selector '" + selector + "' matched feature '" + feature + "' but no module of kind " +
                    kindFilter.map { it.id }.sorted() + " exists there (available: " +
                    candidates.map { it.kind.id }.sorted() + ")"
            )
        }
        return filtered.map { it.path }.sorted()
    }

    private fun unknownMessage(selector: String): String {
        val needle = selector.removePrefix(":").lowercase()
        val near = (features + nodes.map { it.path })
            .filter { it.lowercase().contains(needle) || needle.contains(it.lowercase()) }
            .distinct().sorted().take(8)
        val hint = if (near.isEmpty()) {
            "no close match; run './gradlew focusReport' with no -Pfocus to list every project"
        } else {
            "did you mean: " + near.joinToString(", ")
        }
        return "focus: unknown selector '" + selector + "' in " + origin + " (" + hint + ")"
    }

    fun serialize(): String = buildString {
        appendLine(HEADER.trimEnd())
        nodes.sortedBy { it.path }.forEach { node ->
            append(node.path).append('\t')
            append(node.relativeDir).append('\t')
            append(node.kind.id).append('\t')
            append(node.platforms.sortedBy { it.ordinal }.joinToString(",") { it.id }).append('\t')
            append(node.feature).append('\t')
            appendLine(
                node.edges
                    .sortedWith(compareBy({ it.scope.ordinal }, { it.target }))
                    .joinToString(",") { it.serialize() }
            )
        }
    }

    companion object {
        const val DEFAULT_RELATIVE_PATH: String = "graph/graph.tsv"

        val HEADER: String = """
            |# gradle-kmp-focus project graph -- SINGLE SOURCE OF TRUTH.
            |# Generated by tools/generate_graph.py; regenerate instead of editing by hand.
            |# Read by dev.luisamartins.focus.settings.FocusSettingsPlugin (settings.include / projectDir)
            |# and by dev.luisamartins.focus.module.KmpModulePlugin (Kotlin source-set dependencies).
            |# columns: projectPath<TAB>projectDir<TAB>kind<TAB>platforms<TAB>feature<TAB>edges
            |# edges: comma separated scope@projectPath, scope in api|implementation|testImplementation
        """.trimMargin()

        fun parse(file: File): ProjectGraph {
            if (!file.isFile) throw GraphException("project graph file not found: " + file.absolutePath)
            return parse(file.readText(), file.absolutePath)
        }

        fun parse(text: String, origin: String): ProjectGraph {
            val nodes = ArrayList<ProjectNode>()
            text.lineSequence().forEachIndexed { index, rawLine ->
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed
                val where = origin + ":" + (index + 1)
                val columns = rawLine.split('\t')
                if (columns.size != 6) {
                    throw GraphException(
                        where + ": expected 6 tab separated columns, found " + columns.size + " in: " + rawLine
                    )
                }
                val path = columns[0].trim()
                if (!path.startsWith(":") || path.length < 2) {
                    throw GraphException(
                        where + ": project path must start with ':' and be non empty, got '" + path + "'"
                    )
                }
                val dir = columns[1].trim()
                if (dir.isEmpty() || dir.startsWith("/") || dir.contains("..")) {
                    throw GraphException(
                        where + ": project dir must be a relative path inside the repository, got '" + dir + "'"
                    )
                }
                val kind = ModuleKind.from(columns[2].trim())
                val platforms = columns[3].trim().split(",").filter { it.isNotBlank() }
                    .map { Platform.from(it.trim()) }.toSet()
                if (platforms.isEmpty()) throw GraphException(where + ": " + path + " declares no platforms")
                val feature = columns[4].trim()
                if (feature.isEmpty()) throw GraphException(where + ": " + path + " declares no feature group")
                val edges = columns[5].trim().split(",").filter { it.isNotBlank() }.map { raw ->
                    val at = raw.indexOf('@')
                    if (at <= 0 || at == raw.length - 1) {
                        throw GraphException(where + ": malformed edge '" + raw + "', expected scope@projectPath")
                    }
                    ProjectEdge(DependencyScope.from(raw.substring(0, at).trim()), raw.substring(at + 1).trim())
                }
                nodes.add(ProjectNode(path, dir, kind, feature, platforms, edges))
            }
            if (nodes.isEmpty()) throw GraphException(origin + ": project graph is empty")
            return ProjectGraph(nodes, origin)
        }
    }
}
