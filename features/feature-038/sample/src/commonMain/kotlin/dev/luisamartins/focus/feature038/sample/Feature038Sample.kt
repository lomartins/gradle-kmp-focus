package dev.luisamartins.focus.feature038.sample

import dev.luisamartins.focus.feature038.impl.Feature038Impl

expect fun samplePlatformTag(): String

object Feature038Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature038Impl.run()
}
