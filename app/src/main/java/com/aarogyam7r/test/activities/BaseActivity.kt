package com.aarogyam7r.test.activities

import android.os.Bundle
import android.view.Window
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.aarogyam7r.test.R
import com.aarogyam7r.test.dialogs.LoadingDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
abstract class BaseActivity : AppCompatActivity() {

    private var dlgLoading: LoadingDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    fun applyPaddingForSystemViews() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val cutout = insets.displayCutout

            v.setPadding(
                systemBars.left + (cutout?.safeInsetLeft ?: 0),
                systemBars.top,
                systemBars.right + (cutout?.safeInsetRight ?: 0),
                systemBars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
        window.setLightStatusBars(true)
    }

    private fun Window.setLightStatusBars(b: Boolean) {
        WindowCompat.getInsetsController(this, decorView).isAppearanceLightStatusBars = b
    }

    fun showLoadingDialog() {
        if (dlgLoading == null) {
            dlgLoading = LoadingDialog(this)
        }

        if (!dlgLoading!!.isShowing) {
            dlgLoading?.show()
        }
    }

    fun closeLoadingDialog() {
        if (dlgLoading == null) {
            return
        }

        if (dlgLoading!!.isShowing) {
            dlgLoading?.dismiss()
        }
    }
}