package com.aarogyam7r.test.utils

import android.os.SystemClock
import android.view.View


abstract class OnOneClickListener : View.OnClickListener {
    private var lastClickTime: Long = 0

    override fun onClick(v: View?) {
        val currentTime: Long = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime > MIN_CLICK_INTERVAL) {
            lastClickTime = currentTime
            onOneClick(v)
        }
    }

    abstract fun onOneClick(v: View?)

    companion object {
        private const val MIN_CLICK_INTERVAL: Long = 1000
    }
}