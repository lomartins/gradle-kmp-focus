package dev.luisamartins.focus.feature097.sample

import dev.luisamartins.focus.feature097.impl.Feature097Impl

expect fun samplePlatformTag(): String

object Feature097Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature097Impl.run()
}
