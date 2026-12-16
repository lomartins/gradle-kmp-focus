package dev.luisamartins.focus.feature028.sample

import dev.luisamartins.focus.feature028.impl.Feature028Impl

expect fun samplePlatformTag(): String

object Feature028Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature028Impl.run()
}
