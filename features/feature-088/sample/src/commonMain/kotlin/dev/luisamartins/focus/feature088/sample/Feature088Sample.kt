package dev.luisamartins.focus.feature088.sample

import dev.luisamartins.focus.feature088.impl.Feature088Impl

expect fun samplePlatformTag(): String

object Feature088Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature088Impl.run()
}
