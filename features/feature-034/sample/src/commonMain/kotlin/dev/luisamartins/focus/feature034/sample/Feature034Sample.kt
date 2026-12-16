package dev.luisamartins.focus.feature034.sample

import dev.luisamartins.focus.feature034.impl.Feature034Impl

expect fun samplePlatformTag(): String

object Feature034Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature034Impl.run()
}
