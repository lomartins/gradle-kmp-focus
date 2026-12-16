package dev.luisamartins.focus.graph

import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Parses the graph once per build invocation and shares it across every project of that build.
 * Keyed by file identity plus modification stamp so an edited graph is never served stale.
 */
object GraphLoader {

    private val cache = ConcurrentHashMap<String, ProjectGraph>()

    fun load(file: File): ProjectGraph {
        val key = file.absolutePath + "|" + file.lastModified() + "|" + file.length()
        return cache.computeIfAbsent(key) { ProjectGraph.parse(file) }
    }

    fun graphFile(rootDir: File, override: String?): File =
        File(rootDir, override ?: ProjectGraph.DEFAULT_RELATIVE_PATH)
}
