package cz.utb.meteodenik

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import android.location.Location
import android.location.LocationManager
import android.content.Context

private const val OPRAVNENI_POLOHA =
    Manifest.permission.ACCESS_COARSE_LOCATION

enum class StavOpravneni {
    NEZNAMY,
    ODMITNUTO,
    ODMITNUTO_NATRVALO,
    UDELENO
}

@Composable
fun PolohaKarta(onPolohaPovolena: () -> Unit = {}) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    fun maOpravneni(): Boolean =
        ContextCompat.checkSelfPermission(
            context, OPRAVNENI_POLOHA
        ) == PackageManager.PERMISSION_GRANTED

    var stav by remember {
        mutableStateOf(
            if (maOpravneni()) StavOpravneni.UDELENO
            else StavOpravneni.NEZNAMY
        )
    }

    var zobrazitVysvetleni by remember {
        mutableStateOf(false)
    }

    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        stav = when {
            povoleno -> StavOpravneni.UDELENO

            activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        activity, OPRAVNENI_POLOHA
                    ) -> StavOpravneni.ODMITNUTO

            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }

        if (povoleno) onPolohaPovolena()
    }

    val aktualniCallback by rememberUpdatedState(onPolohaPovolena)
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (maOpravneni() && stav != StavOpravneni.UDELENO) {
                    stav = StavOpravneni.UDELENO
                    zobrazitVysvetleni = false
                    aktualniCallback()
                } else if (!maOpravneni() &&
                    stav == StavOpravneni.UDELENO
                ) {
                    stav = StavOpravneni.NEZNAMY
                }
            }
        }

        lifecycle?.addObserver(observer)

        onDispose {
            lifecycle?.removeObserver(observer)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (stav) {
                StavOpravneni.UDELENO -> {
                    var poloha by remember {
                        mutableStateOf<Location?>(null)
                    }

                    LaunchedEffect(Unit) {
                        if (maOpravneni()) {
                            val lm = context.getSystemService(
                                Context.LOCATION_SERVICE
                            ) as LocationManager

                            poloha = lm.getProviders(true)
                                .mapNotNull { provider ->
                                    try {
                                        lm.getLastKnownLocation(provider)
                                    } catch (e: SecurityException) {
                                        null
                                    }
                                }
                                .maxByOrNull { it.time }
                        }
                    }

                    Text(stringResource(R.string.poloha_povolena))

                    val p = poloha

                    Text(
                        if (p != null)
                            stringResource(
                                R.string.poloha_souradnice,
                                p.latitude,
                                p.longitude
                            )
                        else
                            stringResource(R.string.poloha_nedostupna)
                    )
                }

                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(stringResource(R.string.poloha_bez_opravneni))

                    Button(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts(
                                    "package", context.packageName, null
                                )
                            )
                        )
                    }) {
                        Text(stringResource(R.string.otevrit_nastaveni))
                    }
                }

                else -> {
                    if (zobrazitVysvetleni) {
                        Text(stringResource(R.string.poloha_vysvetleni))

                        Button(onClick = {
                            zobrazitVysvetleni = false
                            spoustec.launch(OPRAVNENI_POLOHA)
                        }) {
                            Text(stringResource(R.string.poloha_pokracovat))
                        }
                    } else {
                        Button(onClick = {
                            if (activity != null &&
                                ActivityCompat.shouldShowRequestPermissionRationale(
                                    activity, OPRAVNENI_POLOHA
                                )
                            ) {
                                zobrazitVysvetleni = true
                            } else {
                                spoustec.launch(OPRAVNENI_POLOHA)
                            }
                        }) {
                            Text(stringResource(R.string.poloha_zjistit))
                        }
                    }
                }
            }
        }
    }
}