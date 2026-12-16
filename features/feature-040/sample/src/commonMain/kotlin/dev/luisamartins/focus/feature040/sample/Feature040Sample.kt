package dev.luisamartins.focus.feature040.sample

import dev.luisamartins.focus.feature040.impl.Feature040Impl

expect fun samplePlatformTag(): String

object Feature040Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature040Impl.run()
}
