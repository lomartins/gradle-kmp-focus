package dev.luisamartins.focus.feature012.sample

import dev.luisamartins.focus.feature012.impl.Feature012Impl

expect fun samplePlatformTag(): String

object Feature012Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature012Impl.run()
}
