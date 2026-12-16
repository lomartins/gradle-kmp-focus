package dev.luisamartins.focus.feature022.sample

import dev.luisamartins.focus.feature022.impl.Feature022Impl

expect fun samplePlatformTag(): String

object Feature022Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature022Impl.run()
}
