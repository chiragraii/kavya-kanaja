package com.kavyakanaja.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kavyakanaja.R
import com.kavyakanaja.ui.components.PoemCard
import com.kavyakanaja.ui.components.PoemListItem
import com.kavyakanaja.ui.components.SectionHeader
import com.kavyakanaja.viewmodel.PoemUiState

@Composable
fun HomeScreen(
    state: PoemUiState,
    onOpenPoem: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPoet: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall)
                Text(
                    stringResource(R.string.poetry_granary),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(label = stringResource(R.string.stat_poems), value = state.allPoems.size.toString(), modifier = Modifier.weight(1f))
                StatCard(label = stringResource(R.string.stat_poets), value = state.poets.size.toString(), modifier = Modifier.weight(1f))
                StatCard(label = stringResource(R.string.stat_eras), value = state.eras.size.toString(), modifier = Modifier.weight(1f))
            }
        }

        item {
            SectionHeader(
                title = stringResource(R.string.poem_of_the_day),
                actionText = stringResource(R.string.browse),
                onAction = onOpenLibrary
            )
        }

        state.poemOfTheDay?.let { poem ->
            item { PoemCard(poem = poem, onOpen = onOpenPoem) }
        }

        item {
            SectionHeader(title = stringResource(R.string.poet_corner))
        }

        items(state.poets.take(3), key = { it.id }) { poet ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenPoet(poet.id) },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(poet.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        poet.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AssistChip(onClick = {}, label = { Text(poet.era) })
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.recent_additions))
        }

        items(state.allPoems.take(4), key = { it.id }) { poem ->
            PoemListItem(poem = poem, onOpen = onOpenPoem)
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
