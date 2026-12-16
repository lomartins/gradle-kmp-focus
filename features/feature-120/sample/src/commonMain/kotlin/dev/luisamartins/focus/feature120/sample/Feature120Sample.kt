package dev.luisamartins.focus.feature120.sample

import dev.luisamartins.focus.feature120.impl.Feature120Impl

expect fun samplePlatformTag(): String

object Feature120Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature120Impl.run()
}
