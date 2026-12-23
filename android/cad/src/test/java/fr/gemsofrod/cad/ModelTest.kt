package fr.gemsofrod.cad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ModelTest {
    @Test fun ringEditsAreImmutableAndNested() {
        val a = Ring.default()
        val b = a.with("head.off", listOf(1.0, 1.2, 0.0)).with("head.prong.2.len", 1.35)
        assertEquals(listOf(0.0, 0.0, 0.0), a.vec("head.off"))
        assertEquals(listOf(1.0, 1.2, 0.0), b.vec("head.off"))
        assertEquals(1.35, b.numAt("head.prong.2.len", 1.0), 1e-9)
        assertNotEquals(a, b)
        assertNull(b.with("head.off", null).at("head.off"))
    }

    @Test fun sidesRoundTrip() {
        val r = Ring.default().withSides(listOf(Ring.side(-0.5, 4.0, "Gauche"), Ring.side(0.5, 4.0, "Droit")))
        assertEquals(2, r.sides.size)
        assertEquals("Droit", Ring(r.json()).sides[1].getString("label"))
    }

    @Test fun ringSizesFrenchToUsAndUk() {
        assertEquals(17.19, RingSizes.diameterMm(54.0), 0.01)
        assertEquals(7.0, RingSizes.us(54.0), 0.01)          // T54 ≈ US 7
        assertEquals(5.0, RingSizes.us(49.0), 0.51)
        assertEquals("N", RingSizes.uk(54.0).take(1))
    }

    @Test fun projectStoreSavesAndLists() {
        val dir: File = Files.createTempDirectory("projets").toFile()
        val s = ProjectStore(dir)
        val p = Project(name = "Halo Céleste", client = "Mme L.", ring = Ring.default().with("gem", "saphir"))
        s.save(p)
        val back = s.list().single()
        assertEquals("saphir", back.ring.str("gem", ""))
        assertEquals("Mme L.", back.client)
        s.delete(back); assertTrue(s.list().isEmpty())
    }

    @Test fun pricingFollowsTheTariffs() {
        val t = Tariffs(gold18 = 90.50, argent = 1.64, prongSmall = 33.0, prongMid = 55.0, prongLarge = 95.0, bezelSmall = 48.0, bezelLarge = 80.0,
            centerPerCt = 1200.0, accentPerCt = 650.0, accentSetting = 4.5, bead = 2.8, neckMounting = 35.0)
        assertEquals(55.0, Pricing.centerSetting("griffes", 6.5, t)!!, 1e-9)
        assertEquals(33.0, Pricing.centerSetting("griffes", 4.0, t)!!, 1e-9)
        assertEquals(80.0, Pricing.centerSetting("clos", 9.0, t)!!, 1e-9)
        assertNull(Pricing.centerSetting("invisible", 6.0, t))
        assertEquals(90.50, Pricing.pricePerGram("jaune", t)!!, 1e-9)
        assertEquals(1.64, Pricing.pricePerGram("argent", t)!!, 1e-9)
        assertNull(Pricing.pricePerGram("platine", t))                       // pas de prix saisi : « à chiffrer »
        // tarifs vierges (version Play) : rien n'est chiffré
        val empty = Tariffs(); assertTrue(empty.isEmpty)
        assertNull(Pricing.pricePerGram("jaune", empty)); assertNull(Pricing.centerSetting("griffes", 6.5, empty))
        // aller-retour JSON (préférences)
        assertEquals(t, Tariffs.fromJson(t.toJson())); assertEquals(empty, Tariffs.fromJson(empty.toJson()))
    }

    @Test fun caratsOfARoundDiamond() {
        assertEquals(1.02, carats(6.5), 0.01)                // 6,5 mm ≈ 1 ct
    }

    @Test fun catalogParsesTheEngineCatalog() {
        val text = File("src/main/assets/engine/catalog.json").readText()
        val c = Catalog.parse(text)
        assertTrue(c.gems.size >= 78); assertTrue(c.cuts.size >= 32); assertTrue(c.shanks.size >= 14); assertTrue(c.settings.size >= 11)
        assertEquals("Saphir bleu", c.gem("saphir").name)
        Ring.TEMPLATES.forEach { (_, _, r) -> assertTrue(c.cuts.any { it.id == r.str("cut", "rond") }) }
        assertEquals(72, c.motifs.size);   // 64 motifs + 8 pierres d’ornement (lot 3 : rang ondulé, pavé de surface, micro-cluster ; perlage)
        assertEquals(10, c.plateaux.size); assertEquals(15, c.fonts.size)
        // chevalières homme et gravures (30/11/2026) : 5 corps, 41 motifs à graver
        assertEquals(listOf("pose", "monobloc", "anglaise", "tank", "ceinturon"), c.bodies.map { it.id })
        assertEquals(45, c.engravings.size)   // 41 + 4 ajourés (lot 4); assertEquals("Fleur de lys", c.engraving("fleur-de-lys").label)
        assertEquals(listOf("Feuillages", "Fleurs", "Animaux", "Ornements", "Pierres", "Géométrie"), c.motifs.map { it.family }.distinct())
        assertEquals(6.5, c.motif("fleur").size, 1e-9)
        // griffes : une marquise n'accepte qu'un nombre pair (une griffe en face de chaque griffe)
        assertEquals(listOf(4, 6, 8), c.cut("marquise").prongChoices("griffes")); assertTrue(c.cut("marquise").pointed)
        assertEquals(listOf(3, 4, 5, 6, 8), c.cut("rond").prongChoices("griffes")); assertEquals(listOf(3, 4, 6), c.cut("trillion").prongChoices("griffes"))
        // métaux : argent, ors 18, 14 et 9 ct ; prix du 14 ct ramené au titre
        assertTrue(listOf("jaune", "gris", "rose", "vert", "jaune14", "jaune9", "platine", "palladium", "argent").all { id -> c.metals.any { it.id == id } })
        assertEquals(90.5 * 585 / 750, Pricing.pricePerGram("jaune14", Tariffs(gold18 = 90.5))!!, 1e-9)
        assertTrue(c.otherMetals(Ring.free().withElements(listOf(Ring.element("feuille", 0.0, "F"))).withElement(0, "metal", "rose")))
        assertTrue(!c.otherMetals(Ring.free()))
        // dessins d'une version précédente : la copie « en symétrie » devient un vrai miroir, une seule fois
        val old = Ring.free().withElements(listOf(Ring.element("saule", 0.4, "Feuille"), Ring.element("saule", -0.4, "Feuille (symétrie)").put("rot", 160)))
        val up = old.upgraded()
        assertTrue(up.elements[1].getBoolean("mirror")); assertTrue(!up.elements[0].has("mirror"))
        assertEquals(up, up.upgraded())
        val off = up.withElement(1, "mirror", false); assertEquals(off, off.upgraded())
        assertTrue(c.summary(Ring.signet()).startsWith("Chevalière, plateau ovale 11 × 13 mm · gravure « GR » en creux"))
        assertEquals("Création libre · anneau seul", c.summary(Ring.free()))
        val free = Ring.free().withElements(listOf(Ring.element("fleur", 0.0, "Fleur"), Ring.element("feuille", 0.45, "F"), Ring.element("feuille", -0.45, "F2")))
        assertTrue(c.summary(free), c.summary(free).contains("2 × feuille"))
        assertTrue(c.summary(Ring.default()).startsWith("Diamant, rond brillant 6,5 mm"))
    }

    @Test fun modesAndElements() {
        assertEquals(listOf("Chaton", "Corps", "Pierres de décoration"), Ring.default().stageNames)
        assertEquals(listOf("Plateau", "Corps", "Gravure et décor"), Ring.signet().stageNames)
        assertEquals(listOf("Corps", "Éléments", "Pierres de décoration"), Ring.free().stageNames)
        assertEquals(0, Ring.free().elements.size)                          // rien n'est posé d'office
        val r = Ring.free().withElements(listOf(Ring.element("fleur", 0.0, "Fleur"), Ring.element("feuille", 0.45, "Feuille"), Ring.element("feuille", -0.45, "Feuille 2")))
        assertEquals(3, r.elements.size)
        val moved = r.withElement(1, "th", 0.7).withElement(1, "size", 4.5)
        assertEquals(0.7, moved.elements[1].getDouble("th"), 1e-9)
        assertEquals(0.45, r.elements[1].getDouble("th"), 1e-9)                // copie : l'original ne bouge pas
        assertEquals(false, moved.withElement(1, "size", null).elements[1].has("size"))
        val s = Ring.signet().with("signet.text", "AB").with("signet.face", "pierre")
        assertEquals("AB", s.at("signet.text")); assertEquals("pierre", s.at("signet.face")); assertEquals(11.0, s.numAt("signet.w", 0.0), 1e-9)
    }

    @Test fun objBecomesA3mfArchive() {
        // un tétraèdre : 4 sommets, 4 triangles
        val obj = "# test\no t\nv 0 0 0\nv 1 0 0\nv 0 1 0\nv 0 0 1\nf 1 3 2\nf 1 2 4\nf 2 3 4\nf 1 4 3\n".toByteArray()
        val zip = java.util.zip.ZipInputStream(Exports.objTo3mf(obj, "Essai & <test>").inputStream())
        val entries = generateSequence { zip.nextEntry }.associate { it.name to zip.readBytes().toString(Charsets.UTF_8) }
        assertEquals(setOf("[Content_Types].xml", "_rels/.rels", "3D/3dmodel.model"), entries.keys)
        val model = entries.getValue("3D/3dmodel.model")
        assertEquals(4, Regex("<vertex ").findAll(model).count()); assertEquals(4, Regex("<triangle ").findAll(model).count())
        assertTrue(model.contains("unit=\"millimeter\"")); assertTrue(model.contains("<triangle v1=\"0\" v2=\"2\" v3=\"1\"/>"))
        assertTrue(model.contains("Essai &amp; &lt;test>"))
    }
}
