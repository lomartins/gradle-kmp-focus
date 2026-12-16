package dev.luisamartins.focus.feature108.sample

import dev.luisamartins.focus.feature108.impl.Feature108Impl

expect fun samplePlatformTag(): String

object Feature108Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature108Impl.run()
}
