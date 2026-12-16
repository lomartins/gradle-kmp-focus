package dev.luisamartins.focus.feature033.sample

import dev.luisamartins.focus.feature033.impl.Feature033Impl

expect fun samplePlatformTag(): String

object Feature033Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature033Impl.run()
}
