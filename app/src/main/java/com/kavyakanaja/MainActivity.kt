package com.kavyakanaja

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.kavyakanaja.ui.KavyaKanajaApp
import com.kavyakanaja.ui.theme.KavyaKanajaTheme
import com.kavyakanaja.viewmodel.AudioViewModel
import com.kavyakanaja.viewmodel.PoemViewModel
import com.kavyakanaja.viewmodel.VoiceViewModel

class MainActivity : ComponentActivity() {
    private val poemViewModel: PoemViewModel by viewModels()
    private val audioViewModel: AudioViewModel by viewModels()
    private val voiceViewModel: VoiceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 0)
        }

        setContent {
            KavyaKanajaTheme {
                KavyaKanajaApp(
                    poemViewModel = poemViewModel,
                    audioViewModel = audioViewModel,
                    voiceViewModel = voiceViewModel
                )
            }
        }
    }
}
