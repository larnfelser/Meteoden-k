package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val mesto = inputData.getString("mesto")
            ?: return Result.failure()

        Log.d("HistorieWorker", "Spouštím aktualizaci: $mesto")

        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)

            Log.d(
                "HistorieWorker",
                "Načteno ${hodnoty.size} hodnot"
            )

            Result.success(
                workDataOf("pocetDnu" to hodnoty.size)
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            Log.e("HistorieWorker", "Chyba aktualizace", e)

            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}