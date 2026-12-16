package dev.luisamartins.focus.feature055.sample

import dev.luisamartins.focus.feature055.impl.Feature055Impl

expect fun samplePlatformTag(): String

object Feature055Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature055Impl.run()
}
