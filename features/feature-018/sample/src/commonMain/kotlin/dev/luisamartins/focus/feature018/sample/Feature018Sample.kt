package dev.luisamartins.focus.feature018.sample

import dev.luisamartins.focus.feature018.impl.Feature018Impl

expect fun samplePlatformTag(): String

object Feature018Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature018Impl.run()
}
