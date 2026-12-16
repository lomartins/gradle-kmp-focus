package dev.luisamartins.focus.feature036.sample

import dev.luisamartins.focus.feature036.impl.Feature036Impl

expect fun samplePlatformTag(): String

object Feature036Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature036Impl.run()
}
