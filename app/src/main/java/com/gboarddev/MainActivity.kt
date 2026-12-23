package com.gboarddev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.gboarddev.ui.GboardDevApp
import com.gboarddev.ui.MainViewModel
import com.gboarddev.ui.theme.GboardDevTheme
import com.gboarddev.util.IconStyleHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GboardDevTheme {
                GboardDevApp(vm = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            IconStyleHelper.applyPendingIfNeeded(applicationContext)
        }
    }
}
