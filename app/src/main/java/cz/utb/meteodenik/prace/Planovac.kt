package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object Planovac {

    const val HISTORIE = "historie-aktualizace"

    fun naplanujHistorii(context: Context) {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val pozadavek =
            PeriodicWorkRequestBuilder<HistorieWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(podminky)
                .setInputData(workDataOf("mesto" to "Zlín"))
                .addTag("meteo")
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                HISTORIE,
                ExistingPeriodicWorkPolicy.UPDATE,
                pozadavek
            )
    }
}