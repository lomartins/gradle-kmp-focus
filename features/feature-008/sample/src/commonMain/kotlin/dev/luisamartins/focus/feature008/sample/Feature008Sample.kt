package dev.luisamartins.focus.feature008.sample

import dev.luisamartins.focus.feature008.impl.Feature008Impl

expect fun samplePlatformTag(): String

object Feature008Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature008Impl.run()
}
