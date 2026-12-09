package com.example.ucp2pam_0247

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam_0247.ui.theme.UCP2PAM_0247Theme
import com.example.ucp2pam_0247.uicontroller.TernakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2PAM_0247Theme {
                val navController = rememberNavController()
                TernakApp(navController = navController)
            }
        }
    }
}
