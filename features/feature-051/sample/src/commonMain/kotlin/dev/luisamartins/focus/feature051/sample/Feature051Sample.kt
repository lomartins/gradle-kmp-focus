package dev.luisamartins.focus.feature051.sample

import dev.luisamartins.focus.feature051.impl.Feature051Impl

expect fun samplePlatformTag(): String

object Feature051Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature051Impl.run()
}
