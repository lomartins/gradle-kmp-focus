package dev.luisamartins.focus.feature094.sample

import dev.luisamartins.focus.feature094.impl.Feature094Impl

expect fun samplePlatformTag(): String

object Feature094Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature094Impl.run()
}
