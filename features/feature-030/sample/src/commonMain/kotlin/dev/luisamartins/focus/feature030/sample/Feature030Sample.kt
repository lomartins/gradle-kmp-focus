package dev.luisamartins.focus.feature030.sample

import dev.luisamartins.focus.feature030.impl.Feature030Impl

expect fun samplePlatformTag(): String

object Feature030Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature030Impl.run()
}
