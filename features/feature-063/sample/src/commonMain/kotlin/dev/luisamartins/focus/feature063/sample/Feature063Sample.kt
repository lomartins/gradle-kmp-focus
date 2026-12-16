package dev.luisamartins.focus.feature063.sample

import dev.luisamartins.focus.feature063.impl.Feature063Impl

expect fun samplePlatformTag(): String

object Feature063Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature063Impl.run()
}
