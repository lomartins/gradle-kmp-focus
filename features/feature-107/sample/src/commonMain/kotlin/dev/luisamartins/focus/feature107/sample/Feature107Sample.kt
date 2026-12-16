package dev.luisamartins.focus.feature107.sample

import dev.luisamartins.focus.feature107.impl.Feature107Impl

expect fun samplePlatformTag(): String

object Feature107Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature107Impl.run()
}
