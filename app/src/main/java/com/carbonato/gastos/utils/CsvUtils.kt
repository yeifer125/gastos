package com.carbonato.gastos.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.carbonato.gastos.data.Gasto
import java.io.File
import java.io.FileWriter

object CsvUtils {

    /**
     * Exporta la lista de gastos a la carpeta Descargas y devuelve el archivo generado.
     */
    fun exportGastosToDownloads(context: Context, gastos: List<Gasto>, filename: String): File {
        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloads.exists()) downloads.mkdirs()
        val file = File(downloads, filename)

        FileWriter(file).use { writer ->
            writer.append("Cantidad,Categoria,Descripcion,Fecha\n")
            gastos.forEach { gasto ->
                // Uso explícito de gasto.cantidad (Double)
                writer.append("${gasto.cantidad},${gasto.categoria},${gasto.descripcion ?: ""},${gasto.fecha}\n")
            }
        }

        return file
    }

    /**
     * Permite compartir un archivo CSV usando el share sheet de Android.
     */
    fun shareFile(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".provider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir archivo CSV"))
    }

    /**
     * Importa gastos desde un archivo CSV.
     * Convierte la columna "Cantidad" a Double y la columna "Fecha" a Long.
     */
    fun importGastos(file: File): List<Gasto> {
        val gastos = mutableListOf<Gasto>()

        file.forEachLine { line ->
            if (!line.startsWith("Cantidad")) { // Ignora la cabecera
                val parts = line.split(",")

                if (parts.size >= 4) {
                    // Convierte a Double de manera segura, default 0.0
                    val cantidad = parts[0].toDoubleOrNull() ?: 0.0

                    val categoria = parts[1]
                    val descripcion = parts[2]

                    // Convierte fecha a Long, default timestamp actual
                    val fecha = parts[3].toLongOrNull() ?: System.currentTimeMillis()

                    // Crea el objeto Gasto con parámetros explícitos
                    gastos.add(
                        Gasto(
                            cantidad = cantidad,
                            categoria = categoria,
                            descripcion = descripcion,
                            fecha = fecha
                        )
                    )
                }
            }
        }

        return gastos
    }
}
