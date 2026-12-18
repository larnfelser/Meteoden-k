package cz.utb.meteodenik.data.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MestaProviderEntryPoint {
    fun mestoDao(): MestoDao
}

class MestaProvider : ContentProvider() {

    companion object {
        private const val MESTA = 1
        private const val MESTO = 2

        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(MestaKontrakt.AUTHORITY, "mesta", MESTA)
            addURI(MestaKontrakt.AUTHORITY, "mesta/#", MESTO)
        }
    }

    private val dao: MestoDao by lazy {
        EntryPointAccessors.fromApplication(
            requireNotNull(context).applicationContext,
            MestaProviderEntryPoint::class.java
        ).mestoDao()
    }

    override fun onCreate(): Boolean = true

    private fun neznamaUri(uri: Uri): Nothing {
        throw IllegalArgumentException(
            "Neznámé URI: $uri (kód ${matcher.match(uri)})"
        )
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val mesta = when (matcher.match(uri)) {
            MESTA -> dao.vsechnaMesta()
            MESTO -> listOfNotNull(
                dao.najdiMesto(ContentUris.parseId(uri))
            )
            else -> neznamaUri(uri)
        }

        val povoleneSloupce = arrayOf(
            MestaKontrakt.ID,
            MestaKontrakt.NAZEV,
            MestaKontrakt.SIRKA,
            MestaKontrakt.DELKA,
            MestaKontrakt.TEPLOTA
        )

        val sloupce = projection ?: povoleneSloupce

        require(sloupce.all { it in povoleneSloupce })
        require(selection == null && selectionArgs.isNullOrEmpty())
        require(sortOrder == null)

        val cursor = MatrixCursor(sloupce)

        mesta.forEach { mesto ->
            cursor.addRow(
                sloupce.map { sloupec ->
                    when (sloupec) {
                        MestaKontrakt.ID -> mesto.id
                        MestaKontrakt.NAZEV -> mesto.nazev
                        MestaKontrakt.SIRKA -> mesto.sirka
                        MestaKontrakt.DELKA -> mesto.delka
                        MestaKontrakt.TEPLOTA -> mesto.teplota
                        else -> null
                    }
                }.toTypedArray()
            )
        }

        cursor.setNotificationUri(
            requireNotNull(context).contentResolver,
            uri
        )

        return cursor
    }

    override fun getType(uri: Uri): String =
        when (matcher.match(uri)) {
            MESTA -> MestaKontrakt.MIME_DIR
            MESTO -> MestaKontrakt.MIME_ITEM
            else -> neznamaUri(uri)
        }

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri {
        if (matcher.match(uri) != MESTA) {
            neznamaUri(uri)
        }

        val data = requireNotNull(values)

        val mesto = MestoEntity(
            nazev = requireNotNull(
                data.getAsString(MestaKontrakt.NAZEV)
            ),
            sirka = requireNotNull(
                data.getAsDouble(MestaKontrakt.SIRKA)
            ),
            delka = requireNotNull(
                data.getAsDouble(MestaKontrakt.DELKA)
            ),
            teplota = data.getAsDouble(MestaKontrakt.TEPLOTA)
        )

        val id = dao.vlozMesto(mesto)

        val novaUri = ContentUris.withAppendedId(
            MestaKontrakt.URI_MESTA, id
        )

        requireNotNull(context).contentResolver.notifyChange(
            MestaKontrakt.URI_MESTA, null
        )

        return novaUri
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        if (matcher.match(uri) != MESTO) {
            neznamaUri(uri)
        }

        require(selection == null && selectionArgs.isNullOrEmpty())

        val pocet = dao.smazMesto(ContentUris.parseId(uri))

        if (pocet > 0) {
            val resolver = requireNotNull(context).contentResolver
            resolver.notifyChange(uri, null)
            resolver.notifyChange(MestaKontrakt.URI_MESTA, null)
        }

        return pocet
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "Update není podporován."
        )
    }
}