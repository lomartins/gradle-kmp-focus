package dev.luisamartins.focus.feature009.sample

import dev.luisamartins.focus.feature009.impl.Feature009Impl

expect fun samplePlatformTag(): String

object Feature009Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature009Impl.run()
}
