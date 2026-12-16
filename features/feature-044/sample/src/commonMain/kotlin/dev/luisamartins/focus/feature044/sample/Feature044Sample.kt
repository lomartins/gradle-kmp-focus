package dev.luisamartins.focus.feature044.sample

import dev.luisamartins.focus.feature044.impl.Feature044Impl

expect fun samplePlatformTag(): String

object Feature044Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature044Impl.run()
}
