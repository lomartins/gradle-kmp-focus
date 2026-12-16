package dev.luisamartins.focus.feature050.sample

import dev.luisamartins.focus.feature050.impl.Feature050Impl

expect fun samplePlatformTag(): String

object Feature050Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature050Impl.run()
}
