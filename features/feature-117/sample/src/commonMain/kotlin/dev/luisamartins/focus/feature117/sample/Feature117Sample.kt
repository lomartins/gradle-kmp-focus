package dev.luisamartins.focus.feature117.sample

import dev.luisamartins.focus.feature117.impl.Feature117Impl

expect fun samplePlatformTag(): String

object Feature117Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature117Impl.run()
}
