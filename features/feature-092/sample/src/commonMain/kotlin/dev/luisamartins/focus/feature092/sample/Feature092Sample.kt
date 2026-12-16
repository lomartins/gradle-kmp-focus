package dev.luisamartins.focus.feature092.sample

import dev.luisamartins.focus.feature092.impl.Feature092Impl

expect fun samplePlatformTag(): String

object Feature092Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature092Impl.run()
}
