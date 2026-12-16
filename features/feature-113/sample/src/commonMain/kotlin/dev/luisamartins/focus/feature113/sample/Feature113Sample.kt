package dev.luisamartins.focus.feature113.sample

import dev.luisamartins.focus.feature113.impl.Feature113Impl

expect fun samplePlatformTag(): String

object Feature113Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature113Impl.run()
}
