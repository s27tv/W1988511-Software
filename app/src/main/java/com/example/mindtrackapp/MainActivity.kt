package com.example.mindtrackapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.mindtrackapp.data.PreferencesManager
import com.example.mindtrackapp.data.RoomAppRepository
import com.example.mindtrackapp.data.local.MindTrackDatabase
import com.example.mindtrackapp.navigation.AppNav
import com.example.mindtrackapp.ui.theme.AppBackground
import com.example.mindtrackapp.ui.theme.MindTrackTheme
import com.example.mindtrackapp.viewmodel.MindTrackViewModel
import com.example.mindtrackapp.viewmodel.MindTrackViewModelFactory
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
                applicationContext,
                MindTrackDatabase::class.java,
                "mindtrack_db"
            ).fallbackToDestructiveMigration(false)
            .build()

        val preferencesManager = PreferencesManager(applicationContext)

        val repo = RoomAppRepository(
            habitDao = db.habitDao(),
            habitCompletionDao = db.habitCompletionDao(),
            moodDao = db.moodDao(),
            journalDao = db.journalDao(),
            userDao = db.userDao(),
            preferencesManager = preferencesManager
        )

        val factory = MindTrackViewModelFactory(repo, preferencesManager)

        setContent {
            MindTrackTheme {
                val vm: MindTrackViewModel = viewModel(factory = factory)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppBackground)
                ) {
                    AppNav(vm)
                }
            }
        }
    }
}