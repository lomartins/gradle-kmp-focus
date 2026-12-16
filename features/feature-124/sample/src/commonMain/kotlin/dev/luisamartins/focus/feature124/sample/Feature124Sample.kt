package dev.luisamartins.focus.feature124.sample

import dev.luisamartins.focus.feature124.impl.Feature124Impl

expect fun samplePlatformTag(): String

object Feature124Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature124Impl.run()
}
