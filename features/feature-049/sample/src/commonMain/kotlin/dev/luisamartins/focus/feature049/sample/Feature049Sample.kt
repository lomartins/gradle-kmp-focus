package dev.luisamartins.focus.feature049.sample

import dev.luisamartins.focus.feature049.impl.Feature049Impl

expect fun samplePlatformTag(): String

object Feature049Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature049Impl.run()
}
