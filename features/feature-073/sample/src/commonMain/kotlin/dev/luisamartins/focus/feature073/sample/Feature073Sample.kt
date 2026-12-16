package dev.luisamartins.focus.feature073.sample

import dev.luisamartins.focus.feature073.impl.Feature073Impl

expect fun samplePlatformTag(): String

object Feature073Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature073Impl.run()
}
