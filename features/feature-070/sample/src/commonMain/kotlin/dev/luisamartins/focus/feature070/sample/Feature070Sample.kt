package dev.luisamartins.focus.feature070.sample

import dev.luisamartins.focus.feature070.impl.Feature070Impl

expect fun samplePlatformTag(): String

object Feature070Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature070Impl.run()
}
