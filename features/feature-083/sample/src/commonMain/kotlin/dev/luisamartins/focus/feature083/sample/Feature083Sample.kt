package dev.luisamartins.focus.feature083.sample

import dev.luisamartins.focus.feature083.impl.Feature083Impl

expect fun samplePlatformTag(): String

object Feature083Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature083Impl.run()
}
