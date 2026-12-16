package dev.luisamartins.focus.feature011.sample

import dev.luisamartins.focus.feature011.impl.Feature011Impl

expect fun samplePlatformTag(): String

object Feature011Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature011Impl.run()
}
