package com.example.iberia.presentation.view.functionalities.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iberia.presentation.R
import com.example.iberia.presentation.common.Dimensions

@Composable
fun SearchApp(viewModel: SearchViewModel = hiltViewModel()) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableIntStateOf(NO_SELECTION) }
    val selectedCharacter = (uiState as? SearchUiState.Results)
        ?.characters
        ?.firstOrNull { it.id == selectedId }
    BackHandler(enabled = selectedCharacter != null) { selectedId = NO_SELECTION }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (selectedCharacter == null) {
                SearchScreen(
                    query = query,
                    uiState = uiState,
                    onQueryChanged = viewModel::onQueryChanged,
                    onRetry = viewModel::retry,
                    onCharacterSelected = { selectedId = it.id },
                )
            } else {
                CharacterSummaryScreen(selectedCharacter) { selectedId = NO_SELECTION }
            }
        }
    }
}

@Composable
fun SearchScreen(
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
            SearchUiState.Initial -> StatusMessage(stringResource(R.string.search_initial))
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
            modifier = Modifier.fillMaxWidth().padding(Dimensions.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimensions.medium),
        ) {
            CharacterInitial(character.name, Dimensions.avatar)
            Column {
                Text(character.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    character.species,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun CharacterSummaryScreen(character: CharacterViewEntity, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(Dimensions.large)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back_to_search)) }
        Spacer(Modifier.height(Dimensions.large))
        CharacterInitial(character.name, Dimensions.detailAvatar)
        Spacer(Modifier.height(Dimensions.large))
        Text(character.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Dimensions.small))
        Text(
            stringResource(R.string.species_label, character.species),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun CharacterInitial(name: String, size: androidx.compose.ui.unit.Dp) {
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(name.take(1), style = MaterialTheme.typography.titleLarge)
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
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

private const val NO_SELECTION = -1
