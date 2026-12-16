package dev.luisamartins.focus.feature111.sample

import dev.luisamartins.focus.feature111.impl.Feature111Impl

expect fun samplePlatformTag(): String

object Feature111Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature111Impl.run()
}
