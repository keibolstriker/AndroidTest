package com.example.iberia.presentation.view.functionalities.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iberia.presentation.R
import com.example.iberia.presentation.common.Dimensions
import com.example.iberia.presentation.common.CharacterPortrait

@Composable
fun SearchScreen(
    onCharacterSelected: (CharacterViewEntity) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchContent(
        query = query,
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onRetry = viewModel::retry,
        onCharacterSelected = onCharacterSelected,
    )
}

@Composable
private fun SearchContent(
    query: String,
    uiState: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onRetry: () -> Unit,
    onCharacterSelected: (CharacterViewEntity) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(Dimensions.large)) {

        Text(stringResource(R.string.search_title), style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(Dimensions.small))

        Text(
            stringResource(R.string.search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(Dimensions.large))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            label = { Text(stringResource(R.string.search_label)) },
            placeholder = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(Dimensions.large))

        when (uiState) {
            SearchUiState.Initial -> Unit
            SearchUiState.Loading -> LoadingMessage()
            SearchUiState.Empty -> StatusMessage(stringResource(R.string.search_empty))
            SearchUiState.Error -> ErrorMessage(onRetry)

            is SearchUiState.Results -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Dimensions.medium),
            ) {
                items(uiState.characters, key = { it.id }) { character ->
                    CharacterResultCard(character) { onCharacterSelected(character) }
                }
            }
        }
    }
}
@Composable
private fun CharacterResultCard(character: CharacterViewEntity, onClick: () -> Unit) {

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier.fillMaxWidth().height(Dimensions.resultImage),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            CharacterPortrait(character.name, character.imageUrl, Dimensions.resultImage, RectangleShape)

            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = Dimensions.medium, vertical = Dimensions.small),
                verticalArrangement = Arrangement.Center,
            ) {

                Text(character.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)

                Text(
                    character.species,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(Dimensions.small))

                Text(
                    stringResource(R.string.open_detail),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun StatusMessage(message: String) {

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LoadingMessage() {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {

        CircularProgressIndicator()

        Spacer(Modifier.height(Dimensions.medium))

        Text(stringResource(R.string.search_loading))
    }
}

@Composable
private fun ErrorMessage(onRetry: () -> Unit) {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {

        Text(stringResource(R.string.search_error), style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(Dimensions.medium))

        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}
