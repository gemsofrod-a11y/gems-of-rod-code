package fr.gemsofrod.encyclopedie.data

import android.content.Context
import android.net.Uri
import java.io.ByteArrayInputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.zip.ZipInputStream

data class StockCsvImportResult(val imported: Int, val skipped: Int, val updated: Int = 0)

/**
 * Importe une archive générée par [StockCsvExporter.exportZip] (« ; »
 * comme séparateur, champs entre guillemets, en-tête sur la première
 * ligne, photos dans « photos/ ») — pensé pour transférer le stock d'un
 * téléphone à un autre, photos comprises. Accepte aussi un simple fichier
 * .csv sans photos (anciens exports, ou fichier édité à la main) : le
 * format est détecté à partir du contenu, pas de l'extension.
 *
 * Chaque ligne est rapprochée du stock existant avant d'être écrite (voir
 * [findDuplicate]) : une correspondance met à jour la fiche existante au
 * lieu d'en créer une nouvelle, pour qu'un import répété du même fichier
 * (catalogue mis à jour, nouvel essai après une première importation)
 * n'empile pas de doublons.
 */
object StockCsvImporter {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
    private const val MIN_COLUMNS = 15
    private val ZIP_MAGIC = byteArrayOf(0x50, 0x4B) // "PK"

    fun import(context: Context, uri: Uri): StockCsvImportResult {
        // Fichier devenu inaccessible, ou trop gros pour la mémoire : rien à importer.
        val bytes = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            ?: return StockCsvImportResult(0, 0)
        return importBytes(context, bytes)
    }

    internal fun importBytes(context: Context, bytes: ByteArray): StockCsvImportResult =
        if (bytes.size >= 2 && bytes[0] == ZIP_MAGIC[0] && bytes[1] == ZIP_MAGIC[1]) {
            importZip(context, bytes)
        } else {
            importRows(context, decodeText(bytes), emptyMap())
        }

    /**
     * L'export de l'app est en UTF-8, mais Excel réenregistre souvent un CSV
     * dans l'encodage Windows : un fichier qui n'est pas de l'UTF-8 valide est
     * relu ainsi, sinon les accents seraient remplacés par des « ? ».
     */
    internal fun decodeText(bytes: ByteArray): String = runCatching {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes))
            .toString()
    }.getOrElse { String(bytes, Charset.forName("windows-1252")) }

    private fun importZip(context: Context, bytes: ByteArray): StockCsvImportResult {
        var csvText: String? = null
        val photos = mutableMapOf<String, ByteArray>()

        // Archive tronquée (téléchargement interrompu) : ce qui a déjà été lu
        // reste utilisable, le reste est ignoré.
        runCatching {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                generateSequence { zip.nextEntry }.forEach { entry ->
                    val content = zip.readBytes()
                    when {
                        entry.name == "stock.csv" -> csvText = decodeText(content)
                        entry.name.startsWith("photos/") -> photos[entry.name.removePrefix("photos/")] = content
                    }
                    zip.closeEntry()
                }
            }
        }

        val text = csvText ?: return StockCsvImportResult(0, 0)
        return importRows(context, text, photos)
    }

    private fun importRows(context: Context, text: String, photos: Map<String, ByteArray>): StockCsvImportResult {
        // Retire le BOM UTF-8 ajouté par l'export, sinon la première colonne
        // du premier champ ("Nom") contiendrait le caractère invisible.
        val cleaned = text.removePrefix("﻿")
        val rows = parseCsv(cleaned)
        if (rows.size <= 1) return StockCsvImportResult(0, 0)

        var imported = 0
        var updated = 0
        var skipped = 0
        // Fiches déjà créées ou mises à jour par ce fichier : deux lignes
        // distinctes du même fichier ne doivent pas fusionner entre elles.
        val touched = mutableSetOf<String>()
        StockRepository.batch {
            rows.drop(1).forEach { fields -> // ignore la ligne d'en-tête
                val item = fieldsToItem(context, fields, photos)
                if (item == null) {
                    skipped++
                    return@forEach
                }
                val existing = findDuplicate(item, StockRepository.allItems(), touched)
                if (existing != null) {
                    if (item.photoFileName != null) StockPhotoStorage.deletePhoto(context, existing.photoFileName)
                    StockRepository.updateItem(mergeImported(existing, item, fields))
                    touched += existing.id
                    updated++
                } else {
                    touched += StockRepository.addItem(item)
                    imported++
                }
            }
        }
        return StockCsvImportResult(imported, skipped, updated)
    }

    /**
     * Fiche [existing] mise à jour par la ligne [fields] déjà lue dans [item].
     * Identité, date de création, suivi de vente et lien vers le catalogue
     * (absents du fichier) sont conservés, de même qu'une valeur que le
     * fichier contient mais qu'on n'a pas su lire : seule une case vide
     * efface réellement la valeur.
     */
    internal fun mergeImported(existing: StockItem, item: StockItem, fields: List<String>): StockItem {
        fun <T> kept(column: Int, read: T?, previous: T?): T? =
            if (read == null && fields[column].isNotBlank()) previous else read
        return item.copy(
            id = existing.id,
            createdAtMillis = existing.createdAtMillis,
            catalogGemId = existing.catalogGemId,
            poidsCarats = kept(2, item.poidsCarats, existing.poidsCarats),
            dateAchatMillis = kept(10, item.dateAchatMillis, existing.dateAchatMillis),
            coutAchat = kept(11, item.coutAchat, existing.coutAchat),
            prixVente = kept(12, item.prixVente, existing.prixVente),
            statut = parseStatus(fields[13]) ?: existing.statut,
            photoFileName = item.photoFileName ?: existing.photoFileName,
            acheteurNom = existing.acheteurNom,
            venteDateMillis = existing.venteDateMillis,
            factureNotes = existing.factureNotes
        )
    }

    /**
     * Cherche une fiche déjà en stock correspondant à [item] : d'abord par
     * référence, sinon par nom et poids identiques — les deux seuls champs
     * qu'on peut raisonnablement attendre stables d'un import à l'autre pour
     * une pierre sans référence. Deux références différentes désignent deux
     * pierres différentes, même de nom et de poids égaux.
     */
    internal fun findDuplicate(item: StockItem, stock: List<StockItem>, touched: Set<String> = emptySet()): StockItem? {
        val reference = item.reference.trim()
        if (reference.isNotEmpty()) {
            stock.find { it.reference.trim().equals(reference, ignoreCase = true) }?.let { return it }
        }
        val nom = item.nom.trim()
        return stock.find {
            it.id !in touched &&
                (reference.isEmpty() || it.reference.isBlank()) &&
                it.nom.trim().equals(nom, ignoreCase = true) && it.poidsCarats == item.poidsCarats
        }
    }

    private fun parseStatus(text: String): StockStatus? =
        StockStatus.entries.find { it.name.equals(text.trim(), ignoreCase = true) }

    private fun fieldsToItem(context: Context, fields: List<String>, photos: Map<String, ByteArray>): StockItem? {
        if (fields.size < MIN_COLUMNS) return null
        val nom = fields[0]
        if (nom.isBlank()) return null

        // Ne réutilise jamais le nom de fichier de l'archive : un nom local
        // frais évite toute collision avec une photo déjà présente ici.
        val photoFileName = fields.getOrNull(15)
            ?.takeIf { it.isNotBlank() }
            ?.let { key -> photos[key] }
            ?.let { imageBytes -> runCatching { StockPhotoStorage.saveImportedPhoto(context, imageBytes) }.getOrNull() }

        return StockItem(
            id = "",
            nom = nom,
            reference = fields[1],
            catalogGemId = null,
            poidsCarats = fields[2].toDecimalOrNull(),
            taille = fields[3],
            couleur = fields[4],
            purete = fields[5],
            traitement = fields[6],
            certificatNumero = fields[7],
            laboratoire = fields[8],
            fournisseur = fields[9],
            dateAchatMillis = runCatching { dateFormat.parse(fields[10])?.time }.getOrNull(),
            coutAchat = fields[11].toDecimalOrNull(),
            prixVente = fields[12].toDecimalOrNull(),
            statut = parseStatus(fields[13]) ?: StockStatus.EN_STOCK,
            notes = fields[14],
            photoFileName = photoFileName,
            createdAtMillis = 0L
        )
    }

    /**
     * Analyseur CSV minimal (« ; » + champs entre guillemets, « "" » pour
     * échapper un guillemet interne) qui suit le format écrit par
     * [StockCsvExporter]. Gère les retours à la ligne à l'intérieur d'un
     * champ entre guillemets (des notes multi-lignes, par exemple) en
     * traitant le texte caractère par caractère plutôt qu'en découpant par
     * ligne — un simple split sur '\n' couperait un tel champ en deux.
     */
    private fun parseCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var field = StringBuilder()
        var row = mutableListOf<String>()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < text.length && text[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(c)
                    }
                }
                c == '"' -> inQuotes = true
                c == ';' -> {
                    row.add(field.toString())
                    field = StringBuilder()
                }
                c == '\r' -> {} // ignoré, la fin de ligne est gérée par '\n'
                c == '\n' -> {
                    row.add(field.toString())
                    field = StringBuilder()
                    if (row.size > 1 || row[0].isNotEmpty()) rows.add(row)
                    row = mutableListOf()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row)
        }
        return rows
    }
}
