package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import java.util.concurrent.ConcurrentHashMap

class MeteoRepositoryImpl(
    private val meteoApi: MeteoApi = Sit.meteoApi
) : MeteoRepository {

    private data class ZaznamVCache(
        val zaznam: MeteoZaznam,
        val stazenoV: Long
    )

    private val cache = ConcurrentHashMap<Int, ZaznamVCache>()

    override suspend fun aktualniPocasi(
        mesto: Mesto,
        vynutitObnovu: Boolean
    ): VysledekSite<MeteoZaznam> {

        val sirka = mesto.sirka
            ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)

        val delka = mesto.delka
            ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)

        val ulozene = cache[mesto.id]

        if (!vynutitObnovu && ulozene != null &&
            System.currentTimeMillis() - ulozene.stazenoV < PLATNOST_CACHE_MS
        ) {
            return VysledekSite.Uspech(ulozene.zaznam)
        }

        return bezpecneVolani {
            val zaznam = meteoApi.pocasi(sirka, delka).toDomain()

            cache[mesto.id] = ZaznamVCache(
                zaznam,
                System.currentTimeMillis()
            )

            zaznam
        }
    }

    private companion object {
        const val PLATNOST_CACHE_MS = 10 * 60 * 1000L
    }
}

object Repozitare {
    val meteo: MeteoRepository by lazy {
        MeteoRepositoryImpl()
    }
}