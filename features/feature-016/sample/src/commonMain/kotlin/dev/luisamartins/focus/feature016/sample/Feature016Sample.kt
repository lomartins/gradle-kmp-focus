package dev.luisamartins.focus.feature016.sample

import dev.luisamartins.focus.feature016.impl.Feature016Impl

expect fun samplePlatformTag(): String

object Feature016Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature016Impl.run()
}
