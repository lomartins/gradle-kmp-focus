package dev.luisamartins.focus.feature037.sample

import dev.luisamartins.focus.feature037.impl.Feature037Impl

expect fun samplePlatformTag(): String

object Feature037Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature037Impl.run()
}
