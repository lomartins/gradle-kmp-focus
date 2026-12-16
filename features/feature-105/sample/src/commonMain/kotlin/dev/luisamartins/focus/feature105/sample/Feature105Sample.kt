package dev.luisamartins.focus.feature105.sample

import dev.luisamartins.focus.feature105.impl.Feature105Impl

expect fun samplePlatformTag(): String

object Feature105Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature105Impl.run()
}
