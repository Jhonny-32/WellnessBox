package org.wellnessbox.project.domain

/**
 * Normaliza un texto para comparar zonas con los `bodyPart` de Firestore sin que
 * importen mayúsculas, acentos o espacios extra.
 */
private fun normalizeZona(s: String): String =
    s.trim().lowercase()
        .replace("á", "a").replace("é", "e").replace("í", "i")
        .replace("ó", "o").replace("ú", "u").replace("ñ", "n")

/**
 * ¿La zona elegida por el usuario corresponde a este `bodyPart`? Comparación tolerante
 * (ignora mayúsculas/acentos y admite coincidencia parcial en cualquier sentido).
 */
fun matchesZona(zona: String, bodyPart: String): Boolean {
    val a = normalizeZona(zona)
    val b = normalizeZona(bodyPart)
    if (a.isBlank() || b.isBlank()) return false
    return a == b || a.contains(b) || b.contains(a)
}
