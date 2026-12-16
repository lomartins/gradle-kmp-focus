package dev.luisamartins.focus.feature066.sample

import dev.luisamartins.focus.feature066.impl.Feature066Impl

expect fun samplePlatformTag(): String

object Feature066Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature066Impl.run()
}
