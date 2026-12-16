package dev.luisamartins.focus.feature082.sample

import dev.luisamartins.focus.feature082.impl.Feature082Impl

expect fun samplePlatformTag(): String

object Feature082Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature082Impl.run()
}
