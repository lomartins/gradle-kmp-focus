package dev.luisamartins.focus.feature118.sample

import dev.luisamartins.focus.feature118.impl.Feature118Impl

expect fun samplePlatformTag(): String

object Feature118Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature118Impl.run()
}
