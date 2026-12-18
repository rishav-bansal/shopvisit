package com.rishav.shopvisit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rishav.shopvisit.di.AppGraph
import com.rishav.shopvisit.ui.VisitApp
import com.rishav.shopvisit.ui.theme.ShopVisitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Only on a fresh launch; avoids appending a new sync request on every rotation.
        if (savedInstanceState == null) {
            AppGraph.get(applicationContext).syncScheduler.schedule()
        }

        setContent {
            ShopVisitTheme {
                VisitApp()
            }
        }
    }
}
