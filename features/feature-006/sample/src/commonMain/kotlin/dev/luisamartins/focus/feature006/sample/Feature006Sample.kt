package dev.luisamartins.focus.feature006.sample

import dev.luisamartins.focus.feature006.impl.Feature006Impl

expect fun samplePlatformTag(): String

object Feature006Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature006Impl.run()
}
