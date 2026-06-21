package org.wellnessbox.project.util

/**
 * Utilidades de fecha sobre strings ISO "yyyy-MM-dd", sin dependencias externas
 * (el proyecto no usa kotlinx-datetime). La comparación lexicográfica de estas
 * strings equivale a la comparación cronológica, lo que permite filtrar rangos.
 */
object DateUtils {

    /** Descompone "yyyy-MM-dd" en (año, mes, día) o null si el formato es inválido. */
    fun parse(dateISO: String): Triple<Int, Int, Int>? {
        val parts = dateISO.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    private fun format(y: Int, m: Int, d: Int): String =
        "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"

    /** Resta un día a una fecha ISO. */
    fun previousDateISO(dateISO: String): String {
        val (y0, m0, d0) = parse(dateISO) ?: return dateISO
        var year = y0; var month = m0; var day = d0 - 1
        if (day < 1) {
            month--
            if (month < 1) { month = 12; year-- }
            day = daysInMonth(month, year)
        }
        return format(year, month, day)
    }

    /** Lista ascendente de N fechas ISO que termina en [endISO] (incluido). */
    fun lastNDatesISO(endISO: String, n: Int): List<String> {
        val result = ArrayDeque<String>()
        var current = endISO
        repeat(n) {
            result.addFirst(current)
            current = previousDateISO(current)
        }
        return result.toList()
    }

    /** Día de la semana con 0 = Lunes … 6 = Domingo. */
    fun dayOfWeekMonday0(dateISO: String): Int {
        val (y, m, d) = parse(dateISO) ?: return 0
        val days = daysFromCivil(y, m, d)
        // 1970-01-01 fue jueves. (days + 3) mod 7 da 0 = Lunes.
        val mod = ((days + 3) % 7).toInt()
        return if (mod < 0) mod + 7 else mod
    }

    /** Primer día del mes de [dateISO]. */
    fun firstOfMonthISO(dateISO: String): String {
        val (y, m, _) = parse(dateISO) ?: return dateISO
        return format(y, m, 1)
    }

    fun dayOfMonth(dateISO: String): Int = parse(dateISO)?.third ?: 1

    fun daysInMonth(month: Int, year: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        else -> 30
    }

    /** Días transcurridos desde 1970-01-01 (algoritmo days_from_civil de H. Hinnant). */
    private fun daysFromCivil(y: Int, m: Int, d: Int): Long {
        val yy = if (m <= 2) y - 1 else y
        val era = (if (yy >= 0) yy else yy - 399) / 400
        val yoe = yy - era * 400
        val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097 + doe - 719468
    }
}
