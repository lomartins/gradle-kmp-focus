package dev.luisamartins.focus.feature053.sample

import dev.luisamartins.focus.feature053.impl.Feature053Impl

expect fun samplePlatformTag(): String

object Feature053Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature053Impl.run()
}
