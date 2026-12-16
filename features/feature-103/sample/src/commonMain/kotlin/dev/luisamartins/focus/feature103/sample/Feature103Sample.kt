package dev.luisamartins.focus.feature103.sample

import dev.luisamartins.focus.feature103.impl.Feature103Impl

expect fun samplePlatformTag(): String

object Feature103Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature103Impl.run()
}
