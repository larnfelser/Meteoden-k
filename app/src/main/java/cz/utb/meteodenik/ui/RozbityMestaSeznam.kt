package cz.utb.meteodenik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R

import androidx.compose.ui.tooling.preview.Preview
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {

    var novyNazev by remember { mutableStateOf("") }
    var mesta by remember { mutableStateOf(listOf("Zlín", "Brno", "Ostrava", "Olomouc")) }

    Column(modifier = modifier.padding(16.dp)) {

        OutlinedTextField(
            value = novyNazev,
            onValueChange = { novyNazev = it },
            label = { Text(stringResource(R.string.mesto_nazev)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            if (novyNazev.isNotBlank() && novyNazev !in mesta) {
                mesta = mesta + novyNazev
                novyNazev = ""
            }
        }) {
            Text(stringResource(R.string.mesto_pridat))
        }

        Text(
            text = stringResource(R.string.debug_pocet_mest, mesta.size),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(8.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mesta, key = { it }) { nazev ->
                var rozbaleno by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { rozbaleno = !rozbaleno }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = nazev, modifier = Modifier.weight(1f))
                            TextButton(onClick = { mesta = mesta - nazev }) {
                                Text(stringResource(R.string.mesto_smazat))
                            }
                        }
                        if (rozbaleno) {
                            Text(
                                text = stringResource(R.string.debug_teplota),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RozbityMestaSeznamPreview() {
    MeteoDenikTheme {
        RozbityMestaSeznam()
    }
}