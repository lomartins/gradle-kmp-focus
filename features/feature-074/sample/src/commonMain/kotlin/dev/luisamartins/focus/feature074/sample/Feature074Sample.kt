package dev.luisamartins.focus.feature074.sample

import dev.luisamartins.focus.feature074.impl.Feature074Impl

expect fun samplePlatformTag(): String

object Feature074Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature074Impl.run()
}
