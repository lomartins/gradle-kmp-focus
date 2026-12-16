package dev.luisamartins.focus.feature057.sample

import dev.luisamartins.focus.feature057.impl.Feature057Impl

expect fun samplePlatformTag(): String

object Feature057Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature057Impl.run()
}
