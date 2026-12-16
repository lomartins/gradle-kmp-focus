package dev.luisamartins.focus.feature084.sample

import dev.luisamartins.focus.feature084.impl.Feature084Impl

expect fun samplePlatformTag(): String

object Feature084Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature084Impl.run()
}
