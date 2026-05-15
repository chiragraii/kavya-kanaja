package com.kavyakanaja.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kavyakanaja.R
import com.kavyakanaja.data.model.Poem
import com.kavyakanaja.data.model.Poet
import com.kavyakanaja.ui.components.AudioControl
import com.kavyakanaja.ui.components.SectionHeader
import com.kavyakanaja.ui.components.TappablePoemText

@Composable
fun PoemDetailScreen(
    poem: Poem?,
    poet: Poet?,
    isPlaying: Boolean,
    isSpeaking: Boolean,
    onToggleAudio: (String?) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onOpenPoet: (String) -> Unit
) {
    if (poem == null) {
        EmptyState(stringResource(R.string.poem_not_found))
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(poem.title, style = MaterialTheme.typography.displaySmall)
                Text(
                    poem.poetName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(poem.era) })
                    AssistChip(onClick = {}, label = { Text(poem.genre) })
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AudioControl(
                        audioAsset = poem.audioAsset,
                        isPlaying = isPlaying,
                        isSpeaking = isSpeaking,
                        onToggle = onToggleAudio,
                        onSpeak = {
                            if (isSpeaking) onStopSpeaking()
                            else onSpeak(poem.lines.joinToString("\n"))
                        }
                    )
                    TappablePoemText(poem = poem)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.bhavartha), style = MaterialTheme.typography.titleLarge)
                        IconButton(onClick = { 
                            if (isSpeaking) onStopSpeaking()
                            else onSpeak(poem.summary) 
                        }) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Filled.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.listen),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(poem.summary, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        poet?.let {
            item {
                SectionHeader(title = stringResource(R.string.stat_poets))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(it.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            it.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { onOpenPoet(it.id) }) {
                            Text(stringResource(R.string.open_profile))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, style = MaterialTheme.typography.titleLarge)
    }
}
