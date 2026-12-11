package com.ikhlas.library

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Color.rgb(245, 250, 245))
        }

        val title = TextView(this).apply {
            text = "اخلاص کتابتون"
            textSize = 28f
            setTextColor(Color.rgb(25, 110, 65))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "د پښتو او انګلیسي کتابونو افلاین کتابتون"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 30)
        }

        val admin = TextView(this).apply {
            text = "ترتیب کوونکی"
            textSize = 15f
            setTextColor(Color.rgb(25, 110, 65))
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(admin)

        setContentView(root)
    }
}
