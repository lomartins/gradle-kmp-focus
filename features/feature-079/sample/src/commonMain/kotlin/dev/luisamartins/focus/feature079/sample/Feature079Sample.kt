package dev.luisamartins.focus.feature079.sample

import dev.luisamartins.focus.feature079.impl.Feature079Impl

expect fun samplePlatformTag(): String

object Feature079Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature079Impl.run()
}
