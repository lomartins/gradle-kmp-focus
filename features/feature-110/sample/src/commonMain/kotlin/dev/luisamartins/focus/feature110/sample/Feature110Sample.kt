package dev.luisamartins.focus.feature110.sample

import dev.luisamartins.focus.feature110.impl.Feature110Impl

expect fun samplePlatformTag(): String

object Feature110Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature110Impl.run()
}
