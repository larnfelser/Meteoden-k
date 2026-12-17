package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.textRes
import cz.utb.meteodenik.ui.textProUzivatele
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailObrazovka(
    mesto: Mesto?,
    nacitaSe: Boolean,
    chyba: DuvodSelhani?,
    onObnovit: () -> Unit,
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (nacitaSe) {
                CircularProgressIndicator()
                Text(stringResource(R.string.nacitam))
            }

            if (chyba != null) {
                Text(
                    text = stringResource(chyba.textProUzivatele()),
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = onObnovit,
                    enabled = !nacitaSe
                ) {
                    Text(stringResource(R.string.zkusit_znovu))
                }
            }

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

            mesto?.pocasi?.let { pocasi ->
                Text(stringResource(pocasi.stav.textRes()))

                Text(
                    stringResource(
                        R.string.detail_vlhkost,
                        pocasi.vlhkostProcent
                    )
                )

                Text(
                    stringResource(
                        R.string.detail_vitr,
                        pocasi.rychlostVetruKmH
                    )
                )

                Text(
                    stringResource(
                        R.string.detail_cas,
                        pocasi.cas.format(
                            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                        )
                    )
                )
            }

            if (chyba == null) {
                Button(
                    onClick = onObnovit,
                    enabled = !nacitaSe &&
                            mesto?.sirka != null &&
                            mesto.delka != null
                ) {
                    Text(stringResource(R.string.obnovit))
                }
            }
        }
    }
}