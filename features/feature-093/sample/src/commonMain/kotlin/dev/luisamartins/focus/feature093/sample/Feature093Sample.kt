package dev.luisamartins.focus.feature093.sample

import dev.luisamartins.focus.feature093.impl.Feature093Impl

expect fun samplePlatformTag(): String

object Feature093Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature093Impl.run()
}
