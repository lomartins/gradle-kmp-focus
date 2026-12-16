package dev.luisamartins.focus.feature041.sample

import dev.luisamartins.focus.feature041.impl.Feature041Impl

expect fun samplePlatformTag(): String

object Feature041Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature041Impl.run()
}
