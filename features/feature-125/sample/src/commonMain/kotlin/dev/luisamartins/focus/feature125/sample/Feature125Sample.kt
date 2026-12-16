package dev.luisamartins.focus.feature125.sample

import dev.luisamartins.focus.feature125.impl.Feature125Impl

expect fun samplePlatformTag(): String

object Feature125Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature125Impl.run()
}
