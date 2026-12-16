package dev.luisamartins.focus.feature077.sample

import dev.luisamartins.focus.feature077.impl.Feature077Impl

expect fun samplePlatformTag(): String

object Feature077Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature077Impl.run()
}
