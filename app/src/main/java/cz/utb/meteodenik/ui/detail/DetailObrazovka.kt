package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailObrazovka(
    mesto: Mesto?,
    onZpet: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        mesto?.nazev
                            ?: stringResource(R.string.mesto_nezname)
                    )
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
        ) {
            val teplota = mesto?.teplotaC

            Text(
                text = if (mesto != null && teplota != null)
                    stringResource(
                        R.string.detail_souhrn,
                        mesto.nazev,
                        teplota
                    )
                else
                    stringResource(R.string.teplota_neznama)
            )
        }
    }
}