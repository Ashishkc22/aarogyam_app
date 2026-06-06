package com.aarogyam7r.test.activities.location

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.BaseActivity
import com.aarogyam7r.test.databinding.ActivityLocationSet2Binding

class LocationSetActivity : BaseActivity() {

    private lateinit var binding: ActivityLocationSet2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationSet2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
}