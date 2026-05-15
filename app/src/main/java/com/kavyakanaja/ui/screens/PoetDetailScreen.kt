package com.kavyakanaja.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import com.kavyakanaja.data.model.Poem
import com.kavyakanaja.data.model.Poet
import com.kavyakanaja.ui.components.PoemListItem
import com.kavyakanaja.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoetDetailScreen(
    poet: Poet?,
    poems: List<Poem>,
    onOpenPoem: (String) -> Unit
) {
    if (poet == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.poet_not_found), style = MaterialTheme.typography.titleLarge)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(poet.name, style = MaterialTheme.typography.displaySmall)
                Text(
                    poet.years,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                AssistChip(onClick = {}, label = { Text(poet.era) })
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(stringResource(R.string.biography), style = MaterialTheme.typography.titleLarge)
                    Text(poet.bio, style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.famous_works), style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        poet.famousWorks.forEach { work ->
                            AssistChip(onClick = {}, label = { Text(work) })
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.stat_poems))
        }

        items(poems, key = { it.id }) { poem ->
            PoemListItem(poem = poem, onOpen = onOpenPoem)
        }
    }
}
