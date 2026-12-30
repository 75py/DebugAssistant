package com.nagopy.android.debugassistant.acceptance

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

/**
 * The browser during the tests. It shows the address that the app opened, so a wrong address
 * fails the test, and the network does not matter.
 */
class LinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            TextView(this).apply {
                text = intent.dataString
                gravity = Gravity.CENTER
                textSize = 20f
            },
        )
    }
}
