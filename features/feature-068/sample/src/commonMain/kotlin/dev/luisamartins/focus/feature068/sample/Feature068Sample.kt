package dev.luisamartins.focus.feature068.sample

import dev.luisamartins.focus.feature068.impl.Feature068Impl

expect fun samplePlatformTag(): String

object Feature068Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature068Impl.run()
}
