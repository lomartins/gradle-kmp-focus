package dev.luisamartins.focus.feature003.sample

import dev.luisamartins.focus.feature003.impl.Feature003Impl

expect fun samplePlatformTag(): String

object Feature003Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature003Impl.run()
}
