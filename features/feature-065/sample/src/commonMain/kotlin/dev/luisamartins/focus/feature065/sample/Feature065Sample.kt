package dev.luisamartins.focus.feature065.sample

import dev.luisamartins.focus.feature065.impl.Feature065Impl

expect fun samplePlatformTag(): String

object Feature065Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature065Impl.run()
}
