package dev.luisamartins.focus.feature024.sample

import dev.luisamartins.focus.feature024.impl.Feature024Impl

expect fun samplePlatformTag(): String

object Feature024Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature024Impl.run()
}
