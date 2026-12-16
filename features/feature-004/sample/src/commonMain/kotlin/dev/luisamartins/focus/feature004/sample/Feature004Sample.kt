package dev.luisamartins.focus.feature004.sample

import dev.luisamartins.focus.feature004.impl.Feature004Impl

expect fun samplePlatformTag(): String

object Feature004Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature004Impl.run()
}
