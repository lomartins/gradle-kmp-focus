package dev.luisamartins.focus.feature114.sample

import dev.luisamartins.focus.feature114.impl.Feature114Impl

expect fun samplePlatformTag(): String

object Feature114Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature114Impl.run()
}
