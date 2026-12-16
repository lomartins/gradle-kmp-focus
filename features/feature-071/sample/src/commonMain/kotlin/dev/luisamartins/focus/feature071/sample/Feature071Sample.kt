package dev.luisamartins.focus.feature071.sample

import dev.luisamartins.focus.feature071.impl.Feature071Impl

expect fun samplePlatformTag(): String

object Feature071Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature071Impl.run()
}
