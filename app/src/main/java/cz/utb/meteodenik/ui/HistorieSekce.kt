package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import java.util.Locale

@Composable
fun HistorieSekce(
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Button(
            onClick = viewModel::nactiHistorii,
            enabled = !stav.nacitaSe
        ) {
            Text(stringResource(R.string.historie_nacist))
        }

        when {
            stav.nacitaSe -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            stav.chyba != null -> {
                Text(
                    text = stringResource(
                        R.string.historie_chyba,
                        stav.chyba.orEmpty()
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            stav.hodnoty.isNotEmpty() -> {
                Text(
                    stav.hodnoty.joinToString(", ") {
                        String.format(
                            Locale.getDefault(),
                            "%.1f °C",
                            it
                        )
                    }
                )
            }
        }
    }
}