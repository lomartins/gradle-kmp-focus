package dev.luisamartins.focus.feature095.sample

import dev.luisamartins.focus.feature095.impl.Feature095Impl

expect fun samplePlatformTag(): String

object Feature095Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature095Impl.run()
}
