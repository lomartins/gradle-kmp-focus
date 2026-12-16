package dev.luisamartins.focus.feature056.sample

import dev.luisamartins.focus.feature056.impl.Feature056Impl

expect fun samplePlatformTag(): String

object Feature056Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature056Impl.run()
}
