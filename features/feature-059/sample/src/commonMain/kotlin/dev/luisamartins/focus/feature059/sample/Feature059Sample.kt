package dev.luisamartins.focus.feature059.sample

import dev.luisamartins.focus.feature059.impl.Feature059Impl

expect fun samplePlatformTag(): String

object Feature059Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature059Impl.run()
}
