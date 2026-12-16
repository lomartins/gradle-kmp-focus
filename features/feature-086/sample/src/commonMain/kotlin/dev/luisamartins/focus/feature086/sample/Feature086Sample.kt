package dev.luisamartins.focus.feature086.sample

import dev.luisamartins.focus.feature086.impl.Feature086Impl

expect fun samplePlatformTag(): String

object Feature086Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature086Impl.run()
}
