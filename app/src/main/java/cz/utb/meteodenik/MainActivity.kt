package cz.utb.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.pluralStringResource
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import cz.utb.meteodenik.ui.VizitkaKarta
import cz.utb.meteodenik.navigace.MeteoDenikNavHost
import dagger.hilt.android.AndroidEntryPoint


private const val TAG = "Cyklus"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate (savedInstanceState = $savedInstanceState)")
        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SeznamMestObrazovka(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "MainActivity onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "MainActivity onDestroy (isFinishing = $isFinishing)")
    }
}

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        VizitkaKarta(
            jmeno = "Lilyan Arnfelser",
            obor = "Informační Technologie (Specializace SWI)",
            email = "l_arnfelser@utb.cz"
        )

        PolohaKarta()

        MeteoDenikNavHost()
    }
}

@Preview(showBackground = true)
@Composable
fun MeteoObrazovkaPreview() {
    MeteoDenikTheme {
        SeznamMestObrazovka()
    }
}