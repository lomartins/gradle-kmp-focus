package dev.luisamartins.focus.feature035.sample

import dev.luisamartins.focus.feature035.impl.Feature035Impl

expect fun samplePlatformTag(): String

object Feature035Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature035Impl.run()
}
