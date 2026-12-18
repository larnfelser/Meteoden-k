package cz.utb.meteodenik.ui

import android.content.Intent
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.export.CsvExport
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.res.painterResource

@Composable
fun MestaObrazovka(
    onOtevrit: (Mesto) -> Unit = {},
    viewModel: MestaViewModel = hiltViewModel(),
    onProvider: () -> Unit = {}
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    var novyNazev by rememberSaveable {
        mutableStateOf("")
    }

    MestaObsah(
        mesta = stav.mesta,
        novyNazev = novyNazev,
        jeChyba = stav.jeDuplikat,
        onNovyNazevChange = {
            novyNazev = it
            viewModel.zrusChybu()
        },
        onPridatMesto = {
            val zadanyNazev = novyNazev

            viewModel.pridejMesto(zadanyNazev) {
                if (novyNazev == zadanyNazev) {
                    novyNazev = ""
                }
            }
        },
        onSmazatMesto = viewModel::smazMesto,
        onOtevrit = onOtevrit,
        nacitaSe = stav.nacitaSe,
        chyba = stav.chyba,
        onObnovit = viewModel::obnovPocasi,
        onProvider = onProvider,
        historieObsah = { HistorieSekce() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MestaObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    jeChyba: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onOtevrit: (Mesto) -> Unit = {},
    nacitaSe: Boolean = false,
    chyba: DuvodSelhani? = null,
    onObnovit: () -> Unit = {},
    onProvider: () -> Unit = {},
    historieObsah: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val nazevSdileni = stringResource(R.string.sdilet_csv)
    val scope = rememberCoroutineScope()
    var exportuje by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.app_name))
                },
                actions = {
                    IconButton(
                        onClick = {
                            exportuje = true

                            scope.launch {
                                try {
                                    val uri = withContext(Dispatchers.IO) {
                                        CsvExport.vytvorCsv(context, mesta)
                                    }

                                    val intent = CsvExport.sdilejIntent(uri)

                                    context.startActivity(
                                        Intent.createChooser(
                                            intent,
                                            nazevSdileni
                                        )
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        R.string.export_chyba,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } finally {
                                    exportuje = false
                                }
                            }
                        },
                        enabled = !nacitaSe &&
                                !exportuje &&
                                mesta.isNotEmpty()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = stringResource(R.string.export_csv)
                        )
                    }
                    TextButton(
                        onClick = onObnovit,
                        enabled = !nacitaSe
                    ) {
                        Text(stringResource(R.string.obnovit))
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
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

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

            PridatMestoRadek(
                novyNazev,
                jeChyba,
                onNovyNazevChange,
                onPridatMesto
            )

            Text(
                text = pluralStringResource(
                    R.plurals.mesta_pocet,
                    mesta.size,
                    mesta.size
                ),
                style = MaterialTheme.typography.titleMedium
            )

            TextButton(onClick = onProvider) {
                Text(stringResource(R.string.provider_nadpis))
            }

            historieObsah()
            MestaSeznam(mesta, onSmazatMesto, onOtevrit)
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = {
                Text(stringResource(R.string.mesto_nazev))
            },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                {
                    Text(stringResource(R.string.mesto_duplikat))
                }
            } else null,
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank()
        ) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    onSmazatMesto: (Int) -> Unit,
    onOtevrit: (Mesto) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(mesta, key = { it.id }) { mesto ->
            MestoKarta(
                mesto = mesto,
                onSmazat = { onSmazatMesto(mesto.id) },
                onOtevrit = { onOtevrit(mesto) }
            )
        }
    }
}

@Composable
fun MestoKarta(
    mesto: Mesto,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    onOtevrit: () -> Unit = {}
) {
    val popisSmazani = stringResource(
        R.string.mesto_smazat_popis,
        mesto.nazev
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOtevrit)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    mesto.nazev,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    mesto.teplotaC?.let {
                        stringResource(R.string.teplota_format, it)
                    } ?: stringResource(R.string.teplota_neznama)
                )

                mesto.pocasi?.let {
                    Text(stringResource(it.stav.textRes()))
                }
            }

            TextButton(
                onClick = onSmazat,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics {
                        contentDescription = popisSmazani
                    }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(
    name = "Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun MestaPreview() {
    MeteoDenikTheme {
        MestaObsah(
            UKAZKOVA_MESTA, "", false, {}, {}, {}
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
fun MestaPrazdnyPreview() {
    MeteoDenikTheme {
        MestaObsah(
            emptyList(), "", false, {}, {}, {}
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
fun MestaChybaPreview() {
    MeteoDenikTheme {
        MestaObsah(
            UKAZKOVA_MESTA, "Brno", true, {}, {}, {}
        )
    }
}