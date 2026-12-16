package dev.luisamartins.focus.feature081.sample

import dev.luisamartins.focus.feature081.impl.Feature081Impl

expect fun samplePlatformTag(): String

object Feature081Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature081Impl.run()
}
