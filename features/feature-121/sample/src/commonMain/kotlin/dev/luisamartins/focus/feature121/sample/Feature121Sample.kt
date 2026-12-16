package dev.luisamartins.focus.feature121.sample

import dev.luisamartins.focus.feature121.impl.Feature121Impl

expect fun samplePlatformTag(): String

object Feature121Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature121Impl.run()
}
