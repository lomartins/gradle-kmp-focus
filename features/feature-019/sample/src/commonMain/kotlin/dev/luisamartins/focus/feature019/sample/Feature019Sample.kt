package dev.luisamartins.focus.feature019.sample

import dev.luisamartins.focus.feature019.impl.Feature019Impl

expect fun samplePlatformTag(): String

object Feature019Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature019Impl.run()
}
