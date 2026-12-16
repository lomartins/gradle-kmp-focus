package dev.luisamartins.focus.feature091.sample

import dev.luisamartins.focus.feature091.impl.Feature091Impl

expect fun samplePlatformTag(): String

object Feature091Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature091Impl.run()
}
