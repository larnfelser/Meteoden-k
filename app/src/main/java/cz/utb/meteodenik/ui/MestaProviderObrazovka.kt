package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MestaProviderObrazovka(
    onZpet: () -> Unit,
    viewModel: MestaProviderViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    val radky = stav.mesta.map { mesto ->
        if (mesto.teplota != null) {
            stringResource(
                R.string.provider_radek,
                mesto.id,
                mesto.nazev,
                mesto.teplota
            )
        } else {
            stringResource(
                R.string.provider_bez_mereni,
                mesto.id,
                mesto.nazev
            )
        }
    }

    val vysledek = stav.chyba ?: radky.joinToString("\n")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.provider_nadpis))
                },
                navigationIcon = {
                    TextButton(onClick = onZpet) {
                        Text(stringResource(R.string.zpet))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = viewModel::vsechnaMesta) {
                Text(stringResource(R.string.provider_vsechna))
            }

            Button(onClick = viewModel::mestoDva) {
                Text(stringResource(R.string.provider_mesto_dva))
            }

            Button(onClick = viewModel::neznamaCesta) {
                Text(stringResource(R.string.provider_neznama))
            }

            OutlinedTextField(
                value = vysledek,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(stringResource(R.string.provider_vysledek))
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                isError = stav.chyba != null
            )
        }
    }
}