package dev.luisamartins.focus.feature017.sample

import dev.luisamartins.focus.feature017.impl.Feature017Impl

expect fun samplePlatformTag(): String

object Feature017Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature017Impl.run()
}
