package com.kavyakanaja.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kavyakanaja.R
import com.kavyakanaja.ui.components.FilterChips
import com.kavyakanaja.ui.components.PoemListItem
import com.kavyakanaja.viewmodel.PoemUiState

@Composable
fun LibraryScreen(
    state: PoemUiState,
    onQueryChange: (String) -> Unit,
    onEraChange: (String?) -> Unit,
    onGenreChange: (String?) -> Unit,
    onOpenPoem: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            label = { Text(stringResource(R.string.search_hint)) },
            singleLine = true
        )
        Spacer(Modifier.height(14.dp))
        FilterChips(
            title = stringResource(R.string.era_filter),
            values = state.eras,
            selectedValue = state.selectedEra,
            onSelected = onEraChange
        )
        Spacer(Modifier.height(10.dp))
        FilterChips(
            title = stringResource(R.string.genre_filter),
            values = state.genres,
            selectedValue = state.selectedGenre,
            onSelected = onGenreChange
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.poems_count, state.poems.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (state.poems.isEmpty()) {
            Text(
                text = stringResource(R.string.no_poems_found),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 20.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.poems, key = { it.id }) { poem ->
                PoemListItem(poem = poem, onOpen = onOpenPoem)
            }
        }
    }
}
