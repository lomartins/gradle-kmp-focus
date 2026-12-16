package dev.luisamartins.focus.feature032.sample

import dev.luisamartins.focus.feature032.impl.Feature032Impl

expect fun samplePlatformTag(): String

object Feature032Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature032Impl.run()
}
