package com.kavyakanaja.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.kavyakanaja.R
import com.kavyakanaja.data.model.Poem
import com.kavyakanaja.data.model.WordMeaning

@Composable
fun PoemCard(
    poem: Poem,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen(poem.id) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(poem.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = poem.poetName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.title_read_poem),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = poem.lines.take(3).joinToString("\n"),
                style = MaterialTheme.typography.bodyLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(poem.era) })
                AssistChip(onClick = {}, label = { Text(poem.genre) })
            }
        }
    }
}

@Composable
fun PoemListItem(
    poem: Poem,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen(poem.id) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(poem.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${poem.poetName} • ${poem.era} • ${poem.genre}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.title_read_poem),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun FilterChips(
    title: String,
    values: List<String>,
    selectedValue: String?,
    onSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedValue == null,
                onClick = { onSelected(null) },
                label = { Text(stringResource(R.string.all)) }
            )
            values.forEach { value ->
                FilterChip(
                    selected = selectedValue == value,
                    onClick = { onSelected(value) },
                    label = { Text(value) }
                )
            }
        }
    }
}

@Composable
fun AudioControl(
    audioAsset: String?,
    isPlaying: Boolean,
    isSpeaking: Boolean = false,
    onToggle: (String?) -> Unit,
    onSpeak: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!audioAsset.isNullOrBlank()) {
            Button(
                onClick = { onToggle(audioAsset) }
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) stringResource(R.string.pause) else stringResource(R.string.listen)
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isPlaying) stringResource(R.string.pause) else stringResource(R.string.listen))
            }
            Text(
                text = stringResource(R.string.kannada_recitation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Button(
                onClick = onSpeak
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isSpeaking) stringResource(R.string.pause) else stringResource(R.string.ai_recitation)
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isSpeaking) stringResource(R.string.stop_ai) else stringResource(R.string.ai_recitation))
            }
            Text(
                text = stringResource(R.string.ai_voice_tts),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TappablePoemText(
    poem: Poem,
    modifier: Modifier = Modifier
) {
    val meanings = remember(poem.id) {
        poem.meanings.associateBy { it.word.trim().trimEnd(',', '.', '!', '?', ';', ':') }
    }
    var selectedMeaning by remember { mutableStateOf<WordMeaning?>(null) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        poem.lines.forEach { line ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                line.split(" ").filter { it.isNotBlank() }.forEach { word ->
                    val cleanWord = word.trim().trimEnd(',', '.', '!', '?', ';', ':')
                    val meaning = meanings[cleanWord]
                    Text(
                        text = word,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (meaning != null) FontWeight.Bold else FontWeight.Normal,
                            textDecoration = if (meaning != null) TextDecoration.Underline else TextDecoration.None,
                            color = if (meaning != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        modifier = if (meaning != null) {
                            Modifier.clickable { selectedMeaning = meaning }
                        } else {
                            Modifier
                        }
                    )
                }
            }
        }
    }

    selectedMeaning?.let { meaning ->
        AlertDialog(
            onDismissRequest = { selectedMeaning = null },
            title = { Text(meaning.word) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(meaning.kannada, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        meaning.english,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMeaning = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            OutlinedButton(onClick = onAction) {
                Text(actionText)
            }
        }
    }
}
