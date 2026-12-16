package dev.luisamartins.focus.feature029.sample

import dev.luisamartins.focus.feature029.impl.Feature029Impl

expect fun samplePlatformTag(): String

object Feature029Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature029Impl.run()
}
