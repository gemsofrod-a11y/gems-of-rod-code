package fr.gemsofrod.assistant.security

import fr.gemsofrod.assistant.security.MailScanner.AttachmentInput
import fr.gemsofrod.assistant.security.MailScanner.EmailInput
import fr.gemsofrod.assistant.security.MailScanner.Level
import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tous les fichiers « piégés » ci-dessous sont fabriqués octet par octet :
 * ce ne sont que des signatures inertes, aucun vrai programme malveillant. */
class MailScannerTest {

    private val gmailOk = "mx.google.com; dkim=pass header.i=@gmail.com; spf=pass smtp.mailfrom=x@gmail.com; dmarc=pass header.from=gmail.com"

    private fun chunk(type: String, data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        val len = data.size
        out.write(byteArrayOf((len ushr 24).toByte(), (len ushr 16).toByte(), (len ushr 8).toByte(), len.toByte()))
        val td = type.toByteArray(Charsets.ISO_8859_1) + data
        out.write(td)
        val crc = CRC32().apply { update(td) }.value
        out.write(byteArrayOf((crc ushr 24).toByte(), (crc ushr 16).toByte(), (crc ushr 8).toByte(), crc.toByte()))
        return out.toByteArray()
    }

    private fun png(trailer: ByteArray = ByteArray(0)): ByteArray {
        val sig = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        val ihdr = byteArrayOf(0, 0, 0, 1, 0, 0, 0, 1, 8, 2, 0, 0, 0)
        return sig + chunk("IHDR", ihdr) + chunk("IDAT", Random(1).nextBytes(300)) + chunk("IEND", ByteArray(0)) + trailer
    }

    private fun jpeg(trailer: ByteArray = ByteArray(0)): ByteArray {
        val head = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0, 16) +
            "JFIF\u0000".toByteArray(Charsets.ISO_8859_1) + ByteArray(9) +
            byteArrayOf(0xFF.toByte(), 0xDA.toByte(), 0, 8) + ByteArray(6)
        val scan = Random(2).nextBytes(500).map { if (it == 0xFF.toByte()) 0 else it }.toByteArray()
        return head + scan + byteArrayOf(0xFF.toByte(), 0xD9.toByte()) + trailer
    }

    /** Faux en-tête de programme Windows (MZ + PE), sans aucun code. */
    private fun fakePe(): ByteArray {
        val b = ByteArray(512)
        b[0] = 'M'.code.toByte(); b[1] = 'Z'.code.toByte()
        b[0x3C] = 0x80.toByte()
        b[0x80] = 'P'.code.toByte(); b[0x81] = 'E'.code.toByte()
        return b
    }

    private fun zip(vararg names: String): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z -> names.forEach { z.putNextEntry(ZipEntry(it)); z.write("x".toByteArray()); z.closeEntry() } }
        return out.toByteArray()
    }

    private fun scan(
        from: String = "Maxime <maxime.exemple@gmail.com>",
        html: String = "", text: String = "", replyTo: String = "", auth: String = gmailOk,
        vararg atts: AttachmentInput,
    ) = MailScanner.scan(EmailInput(from = from, replyTo = replyTo, authenticationResults = auth,
        bodyHtml = html, bodyText = text, attachments = atts.toList()))

    private fun MailScanner.Report.titles() = findings.map { it.title }

    // ------------------------------------------------------------ cas sains

    @Test fun simple_demande_de_devis_avec_photo_png_est_sans_danger() {
        val r = scan(text = "Bonjour, voici la bague.", atts = arrayOf(AttachmentInput("62171.png", "image/png", png())))
        assertEquals(r.toText(), Level.SUR, r.level)
        assertEquals("image PNG", r.attachments.single().realType)
        assertTrue(r.summary().startsWith("Sans danger"))
    }

    @Test fun photo_jpeg_normale_est_sans_danger() {
        val r = scan(atts = arrayOf(AttachmentInput("IMG_2041.jpg", "image/jpeg", jpeg())))
        assertEquals(r.toText(), Level.SUR, r.level)
    }

    @Test fun png_recadre_aCropalypse_reste_sans_danger() {
        // Reste d'une capture plus grande : des blocs IDAT puis un second IEND.
        val leftover = Random(3).nextBytes(4000) + chunk("IDAT", Random(4).nextBytes(2000)) + chunk("IEND", ByteArray(0))
        val r = scan(atts = arrayOf(AttachmentInput("62171.png", "image/png", png(leftover))))
        assertEquals(r.toText(), Level.SUR, r.level)
        assertTrue(r.titles().contains("Restes d'une capture d'écran recadrée"))
    }

    @Test fun donnees_aleatoires_avec_MZ_par_hasard_ne_sont_pas_un_programme() {
        val noise = Random(5).nextBytes(5000)
        noise[100] = 'M'.code.toByte(); noise[101] = 'Z'.code.toByte()
        assertTrue(!MailScanner.isPe(noise, 100))
    }

    @Test fun lien_normal_https_est_sans_danger() {
        val r = scan(html = "<a href=\"https://www.gia.edu/report-check\">Vérifier le certificat GIA</a>")
        assertEquals(r.toText(), Level.SUR, r.level)
        assertEquals("www.gia.edu", r.links.single().host)
    }

    @Test fun nom_de_fichier_dans_le_texte_du_lien_n_est_pas_un_lien_deguise() {
        val r = scan(html = "<a href=\"https://www.gems-of-rod.fr/devis\">devis.pdf</a>")
        assertTrue(r.toText(), "Lien déguisé" !in r.titles())
    }

    // ---------------------------------------------------------- pièces jointes

    @Test fun programme_deguise_en_photo_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("bague.jpg", "image/jpeg", fakePe())))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.toText(), r.titles().contains("Programme déguisé"))
    }

    @Test fun double_extension_est_dangereuse() {
        val r = scan(atts = arrayOf(AttachmentInput("photo_bague.jpg.exe", "application/octet-stream", fakePe())))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.titles().contains("Double extension"))
    }

    @Test fun caractere_d_inversion_dans_le_nom_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("bague‮gpj.exe", "image/jpeg", fakePe())))
        assertTrue(r.titles().contains("Nom de fichier truqué"))
    }

    @Test fun programme_cache_apres_une_image_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("bague.png", "image/png", png(fakePe()))))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.toText(), r.titles().contains("Fichier caché dans l'image"))
    }

    @Test fun zip_cache_apres_un_jpeg_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("bague.jpg", "image/jpeg", jpeg(zip("facture.js")))))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.toText(), r.titles().contains("Fichier caché dans l'image"))
    }

    @Test fun page_html_en_piece_jointe_est_dangereuse() {
        val html = "<!DOCTYPE html><html><body><form action=\"https://x.top/p\"><input type=password></form></body></html>"
        val r = scan(atts = arrayOf(AttachmentInput("Devis_Bague.html", "text/html", html.toByteArray())))
        assertEquals(Level.DANGER, r.level)
    }

    @Test fun html_deguise_en_pdf_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("devis.pdf", "application/pdf", "<html><script>location='x'</script></html>".toByteArray())))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.titles().contains("Fichier déguisé"))
    }

    @Test fun svg_avec_script_est_dangereux() {
        val svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>window.location='https://evil.top'</script></svg>"
        val r = scan(atts = arrayOf(AttachmentInput("bague.svg", "image/svg+xml", svg.toByteArray())))
        assertTrue(r.titles().contains("Image SVG piégée"))
    }

    @Test fun pdf_avec_javascript_est_dangereux_et_pdf_simple_est_sain() {
        val bad = "%PDF-1.7\n1 0 obj << /OpenAction 2 0 R >> endobj 2 0 obj << /S /JavaScript /JS (app.alert(1)) >> endobj\n%%EOF".toByteArray()
        assertEquals(Level.DANGER, scan(atts = arrayOf(AttachmentInput("devis.pdf", "application/pdf", bad))).level)
        val ok = "%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n%%EOF".toByteArray()
        val r = scan(atts = arrayOf(AttachmentInput("devis.pdf", "application/pdf", ok)))
        assertEquals(r.toText(), Level.SUR, r.level)
    }

    @Test fun pdf_avec_lien_vers_un_programme_est_signale() {
        val pdf = "%PDF-1.4\n<< /A << /S /URI /URI (https://files.example.top/bague.exe) >> >>\n%%EOF".toByteArray()
        val r = scan(atts = arrayOf(AttachmentInput("photos.pdf", "application/pdf", pdf)))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.titles().contains("Lien vers un programme"))
    }

    @Test fun zip_contenant_un_script_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("photos_bague.zip", "application/zip", zip("IMG_001.jpg", "voir_photos.js"))))
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.titles().contains("Archive contenant des fichiers à risque"))
    }

    @Test fun document_word_a_macros_est_dangereux() {
        val r = scan(atts = arrayOf(AttachmentInput("commande.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            zip("[Content_Types].xml", "word/document.xml", "word/vbaProject.bin"))))
        assertEquals(Level.DANGER, r.level)
    }

    @Test fun document_word_normal_est_sain() {
        val r = scan(atts = arrayOf(AttachmentInput("commande.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            zip("[Content_Types].xml", "word/document.xml", "docProps/core.xml"))))
        assertEquals(r.toText(), Level.SUR, r.level)
    }

    @Test fun piece_trop_grosse_non_analysee_est_a_verifier() {
        val r = scan(atts = arrayOf(AttachmentInput("video.mp4", "video/mp4", null, 40_000_000)))
        assertEquals(Level.ATTENTION, r.level)
    }

    // ------------------------------------------------------------------ liens

    @Test fun lien_qui_affiche_un_site_et_mene_ailleurs_est_dangereux() {
        val r = scan(html = "<a href=\"https://gmail-securite.top/login\">https://accounts.google.com</a>")
        assertEquals(Level.DANGER, r.level)
        assertTrue(r.titles().contains("Lien déguisé"))
    }

    @Test fun lien_vers_une_adresse_ip_est_dangereux() {
        assertEquals(Level.DANGER, scan(text = "Photos ici : http://185.12.44.9/bague/photos").level)
    }

    @Test fun lien_avec_arobase_truque_est_dangereux() {
        val r = scan(text = "https://www.wetransfer.com@evil.example.top/photos")
        assertTrue(r.titles().contains("Adresse de lien truquée"))
        assertEquals("evil.example.top", r.links.single().host)
    }

    @Test fun marque_placee_devant_un_autre_site_est_dangereuse() {
        val r = scan(html = "<a href=\"https://wetransfer.com.download-files.xyz/d/abc\">Télécharger les photos</a>")
        assertTrue(r.toText(), r.titles().contains("Imitation de site"))
    }

    @Test fun punycode_est_dangereux() {
        assertEquals(Level.DANGER, scan(text = "https://xn--gogle-0nf.com/connexion").level)
    }

    @Test fun lien_raccourci_et_lien_de_partage_sont_a_verifier() {
        assertEquals(Level.ATTENTION, scan(text = "Voir https://bit.ly/3xYz").level)
        val r = scan(html = "<a href=\"https://we.tl/t-AbCdEf\">Voir les photos de la bague</a>")
        assertEquals(Level.ATTENTION, r.level)
        assertTrue(r.titles().contains("Lien de partage de fichiers"))
    }

    @Test fun lien_javascript_est_dangereux() {
        assertEquals(Level.DANGER, scan(html = "<a href=\"javascript:alert(1)\">Voir</a>").level)
    }

    @Test fun lien_direct_vers_un_exe_est_dangereux() {
        assertTrue(scan(text = "https://example.com/photos/bague.exe").titles().contains("Lien vers un programme"))
    }

    // ------------------------------------------------------------ expéditeur

    @Test fun dmarc_en_echec_est_dangereux() {
        val r = scan(from = "Service client <no-reply@paypal.com>", auth = "mx.google.com; spf=fail; dkim=none; dmarc=fail")
        assertEquals(Level.DANGER, r.level)
    }

    @Test fun marque_depuis_une_adresse_gratuite_est_a_verifier() {
        val r = scan(from = "Service SumUp <sumup.support.fr@gmail.com>")
        assertTrue(r.titles().contains("Se réclame de « sumup »"))
    }

    @Test fun reply_to_different_est_signale() {
        val r = scan(replyTo = "commandes@autre-domaine.ru")
        assertTrue(r.titles().contains("Réponse détournée"))
    }

    @Test fun nom_affichant_une_autre_adresse_est_dangereux() {
        val r = scan(from = "\"gemsofrod@gmail.com\" <x@mail-pirate.top>")
        assertEquals(Level.DANGER, r.level)
    }

    @Test fun imitation_du_domaine_gems_of_rod_est_dangereuse() {
        assertTrue(scan(from = "Gems of Rod <contact@gems-0f-rod.fr>").titles().contains("Imitation de Gems of Rod"))
    }

    @Test fun vraie_adresse_gems_of_rod_n_est_pas_signalee() {
        val r = scan(from = "Gems of Rod <gemsofrod@gmail.com>")
        assertEquals(r.toText(), Level.SUR, r.level)
    }

    /** Pièce réelle (jamais versionnée : photo d'un client) passée par la
     * propriété système mailscanner.sample — test ignoré sinon. */
    @Test fun echantillon_reel_optionnel() {
        val path = System.getProperty("mailscanner.sample") ?: return
        val f = java.io.File(path)
        val r = scan(atts = arrayOf(AttachmentInput(System.getProperty("mailscanner.name") ?: f.name, "image/png", f.readBytes())))
        println(r.toText())
    }
}
