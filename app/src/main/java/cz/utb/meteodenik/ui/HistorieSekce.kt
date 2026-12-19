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
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkManager
import cz.utb.meteodenik.prace.Planovac

@Composable
fun HistorieSekce(
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val workManager = remember(context) {
        WorkManager.getInstance(context)
    }

    val ulohy by remember(workManager) {
        workManager.getWorkInfosForUniqueWorkFlow(Planovac.HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Button(
            onClick = viewModel::nactiHistorii,
            enabled = !stav.nacitaSe
        ) {
            Text(stringResource(R.string.historie_nacist))
        }

        Button(
            onClick = {
                Planovac.naplanujHistorii(context)
            }
        ) {
            Text(stringResource(R.string.historie_planovat))
        }

        Text(
            stringResource(
                R.string.historie_stav_ulohy,
                ulohy.firstOrNull()?.state?.name
                    ?: stringResource(R.string.historie_nenaplanovano)
            )
        )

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