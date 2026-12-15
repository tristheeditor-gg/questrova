package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.example.ui.AppContent
import com.example.ui.theme.PyQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val firebaseConfigured =
            FirebaseApp.getApps(this).isNotEmpty()

        setContent {
            PyQuestTheme {
                if (firebaseConfigured) {
                    AppContent()
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement =
                                Arrangement.Center,
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Questrova Academy",
                                style = MaterialTheme
                                    .typography.headlineMedium
                            )

                            Spacer(Modifier.height(16.dp))

                            Text("Firebase setup required")

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Configure your own Firebase project " +
                                "and add google-services.json to the " +
                                "app directory. See README.md for " +
                                "setup instructions."
                            )
                        }
                    }
                }
            }
        }
    }
}
