package com.tiketku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.tiketku.app.navigation.AppNav
import com.tiketku.app.ui.theme.TiketKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Graph.init(applicationContext)
        setContent { TiketKuTheme { AppNav() } }
    }
}
