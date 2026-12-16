package dev.luisamartins.focus.feature027.sample

import dev.luisamartins.focus.feature027.impl.Feature027Impl

expect fun samplePlatformTag(): String

object Feature027Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature027Impl.run()
}
