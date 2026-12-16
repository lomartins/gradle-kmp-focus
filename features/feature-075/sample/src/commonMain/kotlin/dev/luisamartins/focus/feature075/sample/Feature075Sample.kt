package dev.luisamartins.focus.feature075.sample

import dev.luisamartins.focus.feature075.impl.Feature075Impl

expect fun samplePlatformTag(): String

object Feature075Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature075Impl.run()
}
