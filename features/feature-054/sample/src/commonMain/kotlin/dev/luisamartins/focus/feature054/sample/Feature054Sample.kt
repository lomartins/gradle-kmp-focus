package dev.luisamartins.focus.feature054.sample

import dev.luisamartins.focus.feature054.impl.Feature054Impl

expect fun samplePlatformTag(): String

object Feature054Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature054Impl.run()
}
