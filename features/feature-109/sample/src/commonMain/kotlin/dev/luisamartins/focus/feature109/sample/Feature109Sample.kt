package dev.luisamartins.focus.feature109.sample

import dev.luisamartins.focus.feature109.impl.Feature109Impl

expect fun samplePlatformTag(): String

object Feature109Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature109Impl.run()
}
