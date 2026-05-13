package com.hastakalashop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.hastakalashop.navigation.AppNavigation
import com.hastakalashop.ui.theme.HastaKalaShopTheme
import com.hastakalashop.utils.NotificationHelper
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hastakalashop.viewmodel.SettingsViewModel
import com.hastakalashop.viewmodel.SettingsViewModelFactory
import com.hastakalashop.data.AppDatabase
import androidx.compose.runtime.collectAsState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(this)
        setContent {
            val database = androidx.compose.runtime.remember { AppDatabase.getDatabase(this) }
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(this, database.saleDao())
            )
            val isDarkTheme = settingsViewModel.isDarkTheme.collectAsState(
                initial = androidx.compose.foundation.isSystemInDarkTheme()
            ).value

            HastaKalaShopTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(settingsViewModel = settingsViewModel)
                }
            }
        }
    }
}
