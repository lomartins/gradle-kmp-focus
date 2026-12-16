package dev.luisamartins.focus.feature045.sample

import dev.luisamartins.focus.feature045.impl.Feature045Impl

expect fun samplePlatformTag(): String

object Feature045Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature045Impl.run()
}
