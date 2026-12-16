package dev.luisamartins.focus.feature069.sample

import dev.luisamartins.focus.feature069.impl.Feature069Impl

expect fun samplePlatformTag(): String

object Feature069Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature069Impl.run()
}
