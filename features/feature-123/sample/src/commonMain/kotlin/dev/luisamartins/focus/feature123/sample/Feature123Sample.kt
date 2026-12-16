package dev.luisamartins.focus.feature123.sample

import dev.luisamartins.focus.feature123.impl.Feature123Impl

expect fun samplePlatformTag(): String

object Feature123Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature123Impl.run()
}
