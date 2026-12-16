package dev.luisamartins.focus.feature014.sample

import dev.luisamartins.focus.feature014.impl.Feature014Impl

expect fun samplePlatformTag(): String

object Feature014Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature014Impl.run()
}
