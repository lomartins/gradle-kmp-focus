package dev.luisamartins.focus.feature064.sample

import dev.luisamartins.focus.feature064.impl.Feature064Impl

expect fun samplePlatformTag(): String

object Feature064Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature064Impl.run()
}
