package dev.luisamartins.focus.feature025.sample

import dev.luisamartins.focus.feature025.impl.Feature025Impl

expect fun samplePlatformTag(): String

object Feature025Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature025Impl.run()
}
