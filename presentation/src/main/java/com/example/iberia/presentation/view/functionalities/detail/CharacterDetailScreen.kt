package com.example.iberia.presentation.view.functionalities.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iberia.presentation.R
import com.example.iberia.presentation.common.Dimensions
import com.example.iberia.presentation.common.CharacterPortrait

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    id: Int,
    onBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.load(id) }

    Scaffold(
        topBar = {
            TopAppBar(

                title = { Text(stringResource(R.string.detail_title)) },

                navigationIcon = {

                    IconButton(onClick = onBack) {

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_search),
                        )
                    }
                },
            )
        },
    ) { contentPadding ->

        Column(modifier = Modifier.fillMaxSize().padding(contentPadding).padding(Dimensions.large)) {

            when (val state = uiState) {

                CharacterDetailUiState.Initial, CharacterDetailUiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

                CharacterDetailUiState.Error -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(stringResource(R.string.detail_error))

                    Spacer(Modifier.height(Dimensions.medium))

                    Button(onClick = viewModel::retry) { Text(stringResource(R.string.retry)) }
                }
                is CharacterDetailUiState.Content -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CharacterPortrait(state.character.name, state.character.imageUrl, Dimensions.portrait)
                    }

                    Spacer(Modifier.height(Dimensions.large))

                    Text(state.character.name, style = MaterialTheme.typography.headlineMedium)

                    Spacer(Modifier.height(Dimensions.large))

                    Text(stringResource(R.string.status_label, state.character.status))

                    Spacer(Modifier.height(Dimensions.small))

                    Text(stringResource(R.string.species_label, state.character.species))

                    Spacer(Modifier.height(Dimensions.small))

                    Text(stringResource(R.string.origin_label, state.character.origin))
                }
            }
        }
    }
}
