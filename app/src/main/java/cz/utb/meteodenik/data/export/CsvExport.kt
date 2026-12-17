package cz.utb.meteodenik.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.Mesto
import java.io.File

object CsvExport {

    private const val JMENO_SOUBORU = "meteodenik.csv"

    fun vytvorCsv(context: Context, mesta: List<Mesto>): Uri {
        val slozka = File(context.filesDir, "export")
        slozka.mkdirs()

        val soubor = File(slozka, JMENO_SOUBORU)

        val csv = buildString {
            append('\uFEFF')
            appendLine("id;mesto;teplota")

            for (mesto in mesta) {
                val teplota = mesto.teplotaC?.toString() ?: ""

                appendLine(
                    "${mesto.id};${escape(mesto.nazev)};$teplota"
                )
            }
        }

        soubor.writeText(csv, Charsets.UTF_8)

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            soubor
        )
    }

    fun sdilejIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    private fun escape(text: String): String {
        return if (text.any {
                it == ';' || it == ',' || it == '"' ||
                        it == '\n' || it == '\r'
            }) {
            "\"${text.replace("\"", "\"\"")}\""
        } else {
            text
        }
    }
}