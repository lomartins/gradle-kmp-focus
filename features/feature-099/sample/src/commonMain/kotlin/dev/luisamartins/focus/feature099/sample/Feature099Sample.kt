package dev.luisamartins.focus.feature099.sample

import dev.luisamartins.focus.feature099.impl.Feature099Impl

expect fun samplePlatformTag(): String

object Feature099Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature099Impl.run()
}
