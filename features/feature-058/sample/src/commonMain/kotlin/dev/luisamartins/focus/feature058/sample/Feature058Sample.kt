package dev.luisamartins.focus.feature058.sample

import dev.luisamartins.focus.feature058.impl.Feature058Impl

expect fun samplePlatformTag(): String

object Feature058Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature058Impl.run()
}
