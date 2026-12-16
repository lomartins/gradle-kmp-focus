package dev.luisamartins.focus.feature039.sample

import dev.luisamartins.focus.feature039.impl.Feature039Impl

expect fun samplePlatformTag(): String

object Feature039Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature039Impl.run()
}
