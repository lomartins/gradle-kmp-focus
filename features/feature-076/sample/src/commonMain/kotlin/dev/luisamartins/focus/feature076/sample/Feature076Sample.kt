package dev.luisamartins.focus.feature076.sample

import dev.luisamartins.focus.feature076.impl.Feature076Impl

expect fun samplePlatformTag(): String

object Feature076Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature076Impl.run()
}
