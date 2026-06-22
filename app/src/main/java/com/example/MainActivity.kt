package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.OmniSecMainContent
import com.example.ui.OmniSecViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Suppress edge-to-edge system overlapping by handling notch inset padding inside compose scaffold
        enableEdgeToEdge()
        
        // Instantiate OmniSec view state model
        val viewModel = ViewModelProvider(this)[OmniSecViewModel::class.java]
        
        setContent {
            MyApplicationTheme(
                darkTheme = true, // Force visual premium cyber obsidian dark-mode
                dynamicColor = false // Force custom high-contrast cyber-green accent tokens
            ) {
                OmniSecMainContent(viewModel = viewModel)
            }
        }
    }
}
