package dev.luisamartins.focus.feature048.sample

import dev.luisamartins.focus.feature048.impl.Feature048Impl

expect fun samplePlatformTag(): String

object Feature048Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature048Impl.run()
}
