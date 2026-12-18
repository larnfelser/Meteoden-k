package cz.utb.meteodenik.data.provider

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class MestoZProvideru(
    val id: Long,
    val nazev: String,
    val teplota: Double?
)

class MestaProviderKlient @Inject constructor(
    @ApplicationContext context: Context
) {
    private val resolver = context.contentResolver

    suspend fun nacti(uri: Uri): List<MestoZProvideru> =
        withContext(Dispatchers.IO) {
            val vysledek = mutableListOf<MestoZProvideru>()

            val projekce = arrayOf(
                MestaKontrakt.ID,
                MestaKontrakt.NAZEV,
                MestaKontrakt.TEPLOTA
            )

            resolver.query(
                uri,
                projekce,
                null,
                null,
                null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    vysledek.add(
                        MestoZProvideru(
                            id = cursor.getLong(0),
                            nazev = cursor.getString(1),
                            teplota = if (cursor.isNull(2))
                                null
                            else
                                cursor.getDouble(2)
                        )
                    )
                }
            }

            vysledek
        }

    suspend fun overMimeTypy() = withContext(Dispatchers.IO) {
        Log.d(
            "MestaProvider",
            "Seznam: ${resolver.getType(MestaKontrakt.URI_MESTA)}"
        )

        val uri = ContentUris.withAppendedId(
            MestaKontrakt.URI_MESTA, 3
        )

        Log.d(
            "MestaProvider",
            "Město: ${resolver.getType(uri)}"
        )
    }
}