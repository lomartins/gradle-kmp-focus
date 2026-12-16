package dev.luisamartins.focus.feature067.sample

import dev.luisamartins.focus.feature067.impl.Feature067Impl

expect fun samplePlatformTag(): String

object Feature067Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature067Impl.run()
}
