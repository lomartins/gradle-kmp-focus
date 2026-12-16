package dev.luisamartins.focus.feature102.sample

import dev.luisamartins.focus.feature102.impl.Feature102Impl

expect fun samplePlatformTag(): String

object Feature102Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature102Impl.run()
}
