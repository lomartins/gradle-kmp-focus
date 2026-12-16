package dev.luisamartins.focus.feature090.sample

import dev.luisamartins.focus.feature090.impl.Feature090Impl

expect fun samplePlatformTag(): String

object Feature090Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature090Impl.run()
}
