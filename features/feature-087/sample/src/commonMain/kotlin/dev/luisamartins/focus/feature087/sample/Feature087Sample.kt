package dev.luisamartins.focus.feature087.sample

import dev.luisamartins.focus.feature087.impl.Feature087Impl

expect fun samplePlatformTag(): String

object Feature087Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature087Impl.run()
}
