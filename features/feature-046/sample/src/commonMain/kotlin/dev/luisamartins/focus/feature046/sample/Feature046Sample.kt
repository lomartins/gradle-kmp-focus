package dev.luisamartins.focus.feature046.sample

import dev.luisamartins.focus.feature046.impl.Feature046Impl

expect fun samplePlatformTag(): String

object Feature046Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature046Impl.run()
}
