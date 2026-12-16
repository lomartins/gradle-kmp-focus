package dev.luisamartins.focus.tooling

import org.gradle.tooling.GradleConnector
import org.gradle.tooling.model.GradleProject
import org.gradle.tooling.model.idea.IdeaProject
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Tooling API probe: a labelled *proxy* for an IDE sync, not an end-to-end IntelliJ or Android
 * Studio import. It asks the same Gradle daemon for the same models an IDE asks for
 * (`GradleProject`, `IdeaProject`) and reports how long the model build took and how many projects
 * came back. Everything an IDE does on top of that (indexing, source-set wiring, plugin-side
 * resolution) is out of scope and must not be read into these numbers.
 *
 * Usage: focus-tooling-probe <repoDir> <runs> <label> [extra gradle arguments...]
 */
fun main(args: Array<String>) {
    if (args.size < 3) {
        System.err.println("usage: focus-tooling-probe <repoDir> <runs> <label> [gradle args...]")
        kotlin.system.exitProcess(2)
    }
    val repoDir = File(args[0]).absoluteFile
    val runs = args[1].toInt()
    val label = args[2]
    val extraArguments = args.drop(3)

    println("model,label,run,wall_ms,projects,arguments")
    for (model in listOf("GradleProject", "IdeaProject")) {
        // one discarded warm-up per model, so the daemon and the model builders are hot
        fetch(repoDir, extraArguments, model)
        for (run in 1..runs) {
            val result = fetch(repoDir, extraArguments, model)
            println(
                listOf(
                    model, label, run, result.first, result.second,
                    "\"" + extraArguments.joinToString(" ") + "\"",
                ).joinToString(",")
            )
        }
    }
}

private fun fetch(repoDir: File, extraArguments: List<String>, model: String): Pair<Long, Int> {
    val connector = GradleConnector.newConnector().forProjectDirectory(repoDir)
    val connection = connector.connect()
    try {
        val sink = ByteArrayOutputStream()
        val started = System.nanoTime()
        val projects: Int = when (model) {
            "GradleProject" -> {
                val builder = connection.model(GradleProject::class.java)
                builder.withArguments(extraArguments)
                builder.setStandardOutput(sink)
                builder.setStandardError(sink)
                count(builder.get())
            }
            "IdeaProject" -> {
                val builder = connection.model(IdeaProject::class.java)
                builder.withArguments(extraArguments)
                builder.setStandardOutput(sink)
                builder.setStandardError(sink)
                builder.get().modules.size
            }
            else -> error("unknown model $model")
        }
        val elapsed = (System.nanoTime() - started) / 1_000_000
        return elapsed to projects
    } finally {
        connection.close()
    }
}

private fun count(project: GradleProject): Int =
    1 + project.children.sumOf { count(it) }
