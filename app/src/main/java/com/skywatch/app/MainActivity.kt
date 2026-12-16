package com.skywatch.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.skywatch.app.navigation.SkyWatchApp
import com.skywatch.app.data.*
import com.skywatch.app.ui.theme.Night
import com.skywatch.app.ui.theme.SkyWatchTheme
import com.skywatch.app.ui.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = SkyWatchDatabase.get(applicationContext)
        val settingsStore = SkyWatchSettingsStore(applicationContext)
        val repository = OfficialAstronomyEventRepository(database.astronomyEvents())
        val settingsViewModel = SettingsViewModel(settingsStore, LocationRepository(applicationContext, settingsStore))
        setContent {
            SkyWatchTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Night) { SkyWatchApp(repository, database.observations(), settingsViewModel) }
            }
        }
    }
}
