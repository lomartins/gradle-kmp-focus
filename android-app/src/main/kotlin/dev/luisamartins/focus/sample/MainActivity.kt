package dev.luisamartins.focus.sample

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import dev.luisamartins.focus.feature000.impl.Feature000Impl
import dev.luisamartins.focus.feature001.impl.Feature001Impl

/**
 * Consumes the same feature modules the JVM and JS samples consume, through the same graph edges.
 * The text it renders is also written to logcat under the tag [TAG] so an automated install check
 * can assert that the multiplatform code really ran on the device.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = buildString {
            appendLine(Feature000Impl.run())
            appendLine(Feature001Impl.run())
        }.trim()
        Log.i(TAG, report)
        setContentView(
            TextView(this).apply {
                textSize = 14f
                text = report
            }
        )
    }

    companion object {
        const val TAG: String = "FocusSample"
    }
}
