package dev.luisamartins.focus.feature080.sample

import dev.luisamartins.focus.feature080.impl.Feature080Impl

expect fun samplePlatformTag(): String

object Feature080Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature080Impl.run()
}
