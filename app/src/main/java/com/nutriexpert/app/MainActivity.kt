package com.nutriexpert.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.nutriexpert.app.navigation.AppNavigation
import com.nutriexpert.app.ui.theme.NutriExpertTheme

/** Igual que en MisNotesAppMVVM: Activity solo monta la UI. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NutriExpertTheme {
                AppNavigation(rememberNavController())
            }
        }
    }
}
