package fr.gemsofrod.encyclopedie.data

import java.net.URLEncoder

/**
 * Construit un lien de recherche Google Maps pour un nom de lieu (mine,
 * région, pays), une adresse ou des coordonnées « latitude, longitude ». Les
 * origines des fiches n'ont pas de coordonnées : Google Maps résout lui-même le
 * nom. Celles de la carte des lieux viennent de [WorldPlaces].
 */
fun googleMapsSearchUrl(placeName: String): String {
    val encoded = URLEncoder.encode(placeName, "UTF-8")
    return "https://www.google.com/maps/search/?api=1&query=$encoded"
}
