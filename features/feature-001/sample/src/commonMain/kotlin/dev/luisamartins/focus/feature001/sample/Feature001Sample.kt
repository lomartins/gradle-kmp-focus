package dev.luisamartins.focus.feature001.sample

import dev.luisamartins.focus.feature001.impl.Feature001Impl

expect fun samplePlatformTag(): String

object Feature001Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature001Impl.run()
}
