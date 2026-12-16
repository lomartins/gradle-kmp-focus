package dev.luisamartins.focus.feature126.sample

import dev.luisamartins.focus.feature126.impl.Feature126Impl

expect fun samplePlatformTag(): String

object Feature126Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature126Impl.run()
}
