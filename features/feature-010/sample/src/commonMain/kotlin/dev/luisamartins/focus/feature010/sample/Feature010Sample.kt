package dev.luisamartins.focus.feature010.sample

import dev.luisamartins.focus.feature010.impl.Feature010Impl

expect fun samplePlatformTag(): String

object Feature010Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature010Impl.run()
}
