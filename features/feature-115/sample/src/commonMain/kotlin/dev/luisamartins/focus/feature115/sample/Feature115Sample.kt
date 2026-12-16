package dev.luisamartins.focus.feature115.sample

import dev.luisamartins.focus.feature115.impl.Feature115Impl

expect fun samplePlatformTag(): String

object Feature115Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature115Impl.run()
}
