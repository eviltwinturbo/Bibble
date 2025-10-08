package com.bibble.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.bibble.app.ui.navigation.BibbleNavigation
import com.bibble.app.ui.theme.BibbleTheme
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    
    private val mainViewModel: MainViewModel by viewModel()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val navController = rememberNavController()
            val currentTheme = mainViewModel.currentTheme.value
            
            BibbleTheme(theme = currentTheme) {
                val colors = LocalBibbleColors.current
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = colors.background
                ) { innerPadding ->
                    BibbleNavigation(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}