package dev.luisamartins.focus.feature000.sample

import dev.luisamartins.focus.feature000.impl.Feature000Impl

expect fun samplePlatformTag(): String

object Feature000Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature000Impl.run()
}
