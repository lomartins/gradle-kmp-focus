package dev.luisamartins.focus.feature119.sample

import dev.luisamartins.focus.feature119.impl.Feature119Impl

expect fun samplePlatformTag(): String

object Feature119Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature119Impl.run()
}
