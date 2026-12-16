package dev.luisamartins.focus.feature047.sample

import dev.luisamartins.focus.feature047.impl.Feature047Impl

expect fun samplePlatformTag(): String

object Feature047Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature047Impl.run()
}
