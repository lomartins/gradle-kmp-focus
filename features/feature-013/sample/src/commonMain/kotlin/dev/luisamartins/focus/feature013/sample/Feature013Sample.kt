package dev.luisamartins.focus.feature013.sample

import dev.luisamartins.focus.feature013.impl.Feature013Impl

expect fun samplePlatformTag(): String

object Feature013Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature013Impl.run()
}
