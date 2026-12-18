package cz.utb.meteodenik.data.provider

import android.net.Uri

object MestaKontrakt {

    const val AUTHORITY = "cz.utb.meteodenik.provider"
    const val CESTA = "mesta"

    val URI_MESTA: Uri =
        Uri.parse("content://$AUTHORITY/$CESTA")

    const val ID = "_id"
    const val NAZEV = "nazev"
    const val SIRKA = "sirka"
    const val DELKA = "delka"
    const val TEPLOTA = "teplota"

    const val MIME_DIR =
        "vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto"

    const val MIME_ITEM =
        "vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto"
}