package dev.luisamartins.focus.feature089.sample

import dev.luisamartins.focus.feature089.impl.Feature089Impl

expect fun samplePlatformTag(): String

object Feature089Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature089Impl.run()
}
