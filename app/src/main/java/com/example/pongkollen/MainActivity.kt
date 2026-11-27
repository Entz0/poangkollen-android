package com.example.pongkollen

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pongkollen.ui.PoangkollenApp
import com.example.pongkollen.ui.theme.PoangkollenTheme
import com.example.pongkollen.ui.viewmodel.PoangkollenViewModel

class MainActivity : ComponentActivity() {

    private var appViewModel: PoangkollenViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val repository = (application as PoangkollenApplication).repository

        setContent {
            PoangkollenTheme {
                val vm: PoangkollenViewModel = viewModel(
                    factory = PoangkollenViewModel.provideFactory(repository)
                )
                appViewModel = vm
                PoangkollenApp(viewModel = vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appViewModel?.refreshDate()
    }
}