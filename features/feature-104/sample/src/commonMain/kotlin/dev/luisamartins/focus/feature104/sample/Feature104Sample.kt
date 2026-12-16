package dev.luisamartins.focus.feature104.sample

import dev.luisamartins.focus.feature104.impl.Feature104Impl

expect fun samplePlatformTag(): String

object Feature104Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature104Impl.run()
}
