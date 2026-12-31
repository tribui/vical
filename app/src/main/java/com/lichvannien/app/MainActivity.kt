package com.lichvannien.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lichvannien.app.ui.AppTab
import com.lichvannien.app.ui.CalendarApp
import com.lichvannien.app.ui.theme.LichVanNienTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = if (intent?.getStringExtra("open_view") == "day") AppTab.DAY else null

        setContent {
            LichVanNienTheme {
                CalendarApp(initialTab = initialTab)
            }
        }
    }
}
