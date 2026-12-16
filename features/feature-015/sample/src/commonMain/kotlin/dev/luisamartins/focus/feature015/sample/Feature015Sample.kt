package dev.luisamartins.focus.feature015.sample

import dev.luisamartins.focus.feature015.impl.Feature015Impl

expect fun samplePlatformTag(): String

object Feature015Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature015Impl.run()
}
