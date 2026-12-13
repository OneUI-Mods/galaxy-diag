package dev.ryuya.galaxydiag

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.DynamicColorsOptions

class GalaxyDiagApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val options = DynamicColorsOptions.Builder()
            .setPrecondition { _, _ -> isMaterialYouEnabled(this) }
            .build()
        DynamicColors.applyToActivitiesIfAvailable(this, options)
        val mode =
            RootRunner.prefs(this)
                .getInt("appearance_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(
            if (mode in listOf(-1, 1, 2)) mode else AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
    }
}
