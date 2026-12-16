package dev.luisamartins.focus.feature072.sample

import dev.luisamartins.focus.feature072.impl.Feature072Impl

expect fun samplePlatformTag(): String

object Feature072Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature072Impl.run()
}
