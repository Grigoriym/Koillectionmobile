package com.grappim.koillectionmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.grappim.koillectionmobile.composeapp.KoillectionAppContent
import com.grappim.koillectionmobile.core.photos.deleteOrphanPhotos

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Before `setContent`: no form can add a photo yet, so the delete takes only orphans.
        deleteOrphanPhotos(restored = savedInstanceState != null)
        setContent {
            KoillectionAppContent()
        }
    }
}
