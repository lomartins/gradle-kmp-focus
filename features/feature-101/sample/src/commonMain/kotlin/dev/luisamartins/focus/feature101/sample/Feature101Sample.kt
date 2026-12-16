package dev.luisamartins.focus.feature101.sample

import dev.luisamartins.focus.feature101.impl.Feature101Impl

expect fun samplePlatformTag(): String

object Feature101Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature101Impl.run()
}
