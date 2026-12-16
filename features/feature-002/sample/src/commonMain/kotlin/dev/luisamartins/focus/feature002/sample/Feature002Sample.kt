package dev.luisamartins.focus.feature002.sample

import dev.luisamartins.focus.feature002.impl.Feature002Impl

expect fun samplePlatformTag(): String

object Feature002Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature002Impl.run()
}
