package dev.luisamartins.focus.feature112.sample

import dev.luisamartins.focus.feature112.impl.Feature112Impl

expect fun samplePlatformTag(): String

object Feature112Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature112Impl.run()
}
