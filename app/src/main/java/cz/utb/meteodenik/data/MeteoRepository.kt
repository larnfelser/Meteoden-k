package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto

interface MeteoRepository {

    suspend fun aktualniPocasi(
        mesto: Mesto,
        vynutitObnovu: Boolean = false
    ): VysledekSite<MeteoZaznam>
}