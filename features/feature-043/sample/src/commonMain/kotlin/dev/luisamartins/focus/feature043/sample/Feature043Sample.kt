package dev.luisamartins.focus.feature043.sample

import dev.luisamartins.focus.feature043.impl.Feature043Impl

expect fun samplePlatformTag(): String

object Feature043Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature043Impl.run()
}
