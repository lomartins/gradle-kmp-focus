package dev.luisamartins.focus.feature096.sample

import dev.luisamartins.focus.feature096.impl.Feature096Impl

expect fun samplePlatformTag(): String

object Feature096Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature096Impl.run()
}
