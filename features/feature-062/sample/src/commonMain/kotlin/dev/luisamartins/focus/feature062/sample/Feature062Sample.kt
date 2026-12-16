package dev.luisamartins.focus.feature062.sample

import dev.luisamartins.focus.feature062.impl.Feature062Impl

expect fun samplePlatformTag(): String

object Feature062Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature062Impl.run()
}
