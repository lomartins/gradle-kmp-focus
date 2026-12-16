package dev.luisamartins.focus.feature127.sample

import dev.luisamartins.focus.feature127.impl.Feature127Impl

expect fun samplePlatformTag(): String

object Feature127Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature127Impl.run()
}
