package dev.luisamartins.focus.feature106.sample

import dev.luisamartins.focus.feature106.impl.Feature106Impl

expect fun samplePlatformTag(): String

object Feature106Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature106Impl.run()
}
