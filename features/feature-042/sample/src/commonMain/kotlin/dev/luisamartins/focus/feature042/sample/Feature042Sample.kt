package dev.luisamartins.focus.feature042.sample

import dev.luisamartins.focus.feature042.impl.Feature042Impl

expect fun samplePlatformTag(): String

object Feature042Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature042Impl.run()
}
