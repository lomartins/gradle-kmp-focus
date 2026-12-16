package dev.luisamartins.focus.feature116.sample

import dev.luisamartins.focus.feature116.impl.Feature116Impl

expect fun samplePlatformTag(): String

object Feature116Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature116Impl.run()
}
