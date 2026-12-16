package dev.luisamartins.focus.feature060.sample

import dev.luisamartins.focus.feature060.impl.Feature060Impl

expect fun samplePlatformTag(): String

object Feature060Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature060Impl.run()
}
