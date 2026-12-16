package dev.luisamartins.focus.feature085.sample

import dev.luisamartins.focus.feature085.impl.Feature085Impl

expect fun samplePlatformTag(): String

object Feature085Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature085Impl.run()
}
