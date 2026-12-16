package dev.luisamartins.focus.feature005.sample

import dev.luisamartins.focus.feature005.impl.Feature005Impl

expect fun samplePlatformTag(): String

object Feature005Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature005Impl.run()
}
