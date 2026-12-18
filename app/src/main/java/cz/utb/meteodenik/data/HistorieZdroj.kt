package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Named

class HistorieZdroj @Inject constructor(
    @Named("io")
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun tydenniHistorie(
        nazevMesta: String
    ): List<Double> = withContext(ioDispatcher) {

        Log.d(
            "Historie",
            "Začátek: $nazevMesta, ${Thread.currentThread().name}"
        )

        try {
            Thread.sleep(2000)

            if (Random.nextInt(4) == 0) {
                error("Historie není k dispozici")
            }

            List(7) {
                Random.nextDouble(-5.0, 28.0)
            }
        } finally {
            Log.d(
                "Historie",
                "Konec: ${Thread.currentThread().name}"
            )
        }
    }
}