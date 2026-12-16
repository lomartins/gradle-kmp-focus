package dev.luisamartins.focus.feature007.sample

import dev.luisamartins.focus.feature007.impl.Feature007Impl

expect fun samplePlatformTag(): String

object Feature007Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature007Impl.run()
}
