package dev.luisamartins.focus.feature098.sample

import dev.luisamartins.focus.feature098.impl.Feature098Impl

expect fun samplePlatformTag(): String

object Feature098Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature098Impl.run()
}
