package dev.luisamartins.focus.feature031.sample

import dev.luisamartins.focus.feature031.impl.Feature031Impl

expect fun samplePlatformTag(): String

object Feature031Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature031Impl.run()
}
