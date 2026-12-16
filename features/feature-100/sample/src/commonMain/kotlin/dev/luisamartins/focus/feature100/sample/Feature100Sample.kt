package dev.luisamartins.focus.feature100.sample

import dev.luisamartins.focus.feature100.impl.Feature100Impl

expect fun samplePlatformTag(): String

object Feature100Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature100Impl.run()
}
