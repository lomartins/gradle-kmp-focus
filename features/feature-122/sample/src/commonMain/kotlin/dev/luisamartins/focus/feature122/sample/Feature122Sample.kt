package dev.luisamartins.focus.feature122.sample

import dev.luisamartins.focus.feature122.impl.Feature122Impl

expect fun samplePlatformTag(): String

object Feature122Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature122Impl.run()
}
