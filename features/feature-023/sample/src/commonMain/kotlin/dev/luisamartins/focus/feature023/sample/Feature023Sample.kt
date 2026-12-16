package dev.luisamartins.focus.feature023.sample

import dev.luisamartins.focus.feature023.impl.Feature023Impl

expect fun samplePlatformTag(): String

object Feature023Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature023Impl.run()
}
