package fr.gemsofrod.cad

/**
 * Variante atelier : grille tarifaire Gems of Rod (backend/app/pricing.py, relevé du 13/09/2026),
 * modifiable ensuite dans « Mes tarifs ». Ce fichier n'entre jamais dans la version Play Store.
 */
object TariffDefaults {
    val initial = Tariffs(
        gold18 = 90.50, platine = 49.75, palladium = 36.13, argent = 1.64,
        prongSmall = 33.0, prongMid = 55.0, prongLarge = 95.0, bezelSmall = 48.0, bezelLarge = 80.0,
        depositPercent = 30, validityDays = 15, date = "13/09/2026", label = "Grille tarifaire Gems of Rod",
    )
}
