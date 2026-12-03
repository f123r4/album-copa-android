package io.github.f123r4.albumcopa.core

import java.text.Normalizer

/**
 * Catálogo estático do Álbum Copa 2026: 999 figurinhas.
 * S26 (1) + FWC (13) + FM (11) + CC (14) + 48 seleções × 20.
 * Por seleção: nº 1 é o escudo metalizado, 2–19 jogadores, 20 foto do time.
 */
data class Secao(
    val code: String,
    val nome: String,
    val tam: Int,
    val grupo: String,
    val foilTodas: Boolean = false,
)

object Catalogo {

    const val GRUPO_ESPECIAIS = "★"
    val GRUPOS: List<String> = listOf(GRUPO_ESPECIAIS) + "ABCDEFGHIJKL".map { it.toString() }

    val SECOES: List<Secao> = listOf(
        Secao("S26", "SOMOS26", 1, GRUPO_ESPECIAIS, foilTodas = true),
        Secao("FWC", "FWC — Copa, sedes e seleções clássicas", 13, GRUPO_ESPECIAIS, foilTodas = true),
        Secao("FM", "FIFA Museum", 11, GRUPO_ESPECIAIS),
        Secao("CC", "Coca-Cola (página extra)", 14, GRUPO_ESPECIAIS),
        Secao("MEX", "México", 20, "A"),
        Secao("RSA", "África do Sul", 20, "A"),
        Secao("KOR", "Coreia do Sul", 20, "A"),
        Secao("CZE", "Tchéquia", 20, "A"),
        Secao("CAN", "Canadá", 20, "B"),
        Secao("BIH", "Bósnia e Herzegovina", 20, "B"),
        Secao("QAT", "Catar", 20, "B"),
        Secao("SUI", "Suíça", 20, "B"),
        Secao("BRA", "Brasil", 20, "C"),
        Secao("MAR", "Marrocos", 20, "C"),
        Secao("HAI", "Haiti", 20, "C"),
        Secao("SCO", "Escócia", 20, "C"),
        Secao("USA", "Estados Unidos", 20, "D"),
        Secao("PAR", "Paraguai", 20, "D"),
        Secao("AUS", "Austrália", 20, "D"),
        Secao("TUR", "Turquia", 20, "D"),
        Secao("GER", "Alemanha", 20, "E"),
        Secao("CUW", "Curaçao", 20, "E"),
        Secao("CIV", "Costa do Marfim", 20, "E"),
        Secao("ECU", "Equador", 20, "E"),
        Secao("NED", "Países Baixos", 20, "F"),
        Secao("JPN", "Japão", 20, "F"),
        Secao("SWE", "Suécia", 20, "F"),
        Secao("TUN", "Tunísia", 20, "F"),
        Secao("BEL", "Bélgica", 20, "G"),
        Secao("EGY", "Egito", 20, "G"),
        Secao("IRN", "Irã", 20, "G"),
        Secao("NZL", "Nova Zelândia", 20, "G"),
        Secao("ESP", "Espanha", 20, "H"),
        Secao("CPV", "Cabo Verde", 20, "H"),
        Secao("KSA", "Arábia Saudita", 20, "H"),
        Secao("URU", "Uruguai", 20, "H"),
        Secao("FRA", "França", 20, "I"),
        Secao("SEN", "Senegal", 20, "I"),
        Secao("IRQ", "Iraque", 20, "I"),
        Secao("NOR", "Noruega", 20, "I"),
        Secao("ARG", "Argentina", 20, "J"),
        Secao("ALG", "Argélia", 20, "J"),
        Secao("AUT", "Áustria", 20, "J"),
        Secao("JOR", "Jordânia", 20, "J"),
        Secao("POR", "Portugal", 20, "K"),
        Secao("COD", "RD Congo", 20, "K"),
        Secao("UZB", "Uzbequistão", 20, "K"),
        Secao("COL", "Colômbia", 20, "K"),
        Secao("ENG", "Inglaterra", 20, "L"),
        Secao("CRO", "Croácia", 20, "L"),
        Secao("GHA", "Gana", 20, "L"),
        Secao("PAN", "Panamá", 20, "L"),
    )

    val TOTAL: Int = SECOES.sumOf { it.tam }

    private val porCodigo: Map<String, Secao> = SECOES.associateBy { it.code }

    fun secao(code: String): Secao? = porCodigo[code]

    fun ehFoil(code: String, n: Int): Boolean {
        val s = porCodigo[code] ?: return false
        return s.foilTodas || (s.tam == 20 && n == 1)
    }

    /** Apelidos comparados sem acento e em minúsculas. */
    val APELIDOS: Map<String, List<String>> = mapOf(
        "MEX" to listOf("mexico"),
        "RSA" to listOf("africa do sul", "africadosul"),
        "KOR" to listOf("coreia do sul", "coreia"),
        "CZE" to listOf("tchequia", "republica tcheca", "chequia"),
        "CAN" to listOf("canada"),
        "BIH" to listOf("bosnia e herzegovina", "bosnia"),
        "QAT" to listOf("catar", "qatar"),
        "SUI" to listOf("suica"),
        "BRA" to listOf("brasil", "brazil"),
        "MAR" to listOf("marrocos"),
        "HAI" to listOf("haiti"),
        "SCO" to listOf("escocia"),
        "USA" to listOf("estados unidos", "eua"),
        "PAR" to listOf("paraguai"),
        "AUS" to listOf("australia"),
        "TUR" to listOf("turquia"),
        "GER" to listOf("alemanha"),
        "CUW" to listOf("curacao", "curacau"),
        "CIV" to listOf("costa do marfim"),
        "ECU" to listOf("equador"),
        "NED" to listOf("paises baixos", "holanda"),
        "JPN" to listOf("japao"),
        "SWE" to listOf("suecia"),
        "TUN" to listOf("tunisia"),
        "BEL" to listOf("belgica"),
        "EGY" to listOf("egito"),
        "IRN" to listOf("ira"),
        "NZL" to listOf("nova zelandia"),
        "ESP" to listOf("espanha"),
        "CPV" to listOf("cabo verde"),
        "KSA" to listOf("arabia saudita", "arabia"),
        "URU" to listOf("uruguai"),
        "FRA" to listOf("franca"),
        "SEN" to listOf("senegal"),
        "IRQ" to listOf("iraque"),
        "NOR" to listOf("noruega"),
        "ARG" to listOf("argentina"),
        "ALG" to listOf("argelia"),
        "AUT" to listOf("austria"),
        "JOR" to listOf("jordania"),
        "POR" to listOf("portugal"),
        "COD" to listOf("rd congo", "congo"),
        "UZB" to listOf("uzbequistao"),
        "COL" to listOf("colombia"),
        "ENG" to listOf("inglaterra"),
        "CRO" to listOf("croacia"),
        "GHA" to listOf("gana", "ghana"),
        "PAN" to listOf("panama"),
        "S26" to listOf("somos26", "somos 26", "s26"),
        "FWC" to listOf("fwc"),
        "FM" to listOf("fm", "museum", "museu"),
        "CC" to listOf("coca", "coca cola", "cocacola"),
    )

    /** Índice apelido → código, incluindo o próprio código FIFA em minúsculas. */
    private val indiceApelidos: Map<String, String> = buildMap {
        for (s in SECOES) put(s.code.lowercase(), s.code)
        for ((code, lista) in APELIDOS) for (a in lista) put(a, code)
    }

    private val MARCAS = "\\p{Mn}+".toRegex()

    fun semAcento(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD).replace(MARCAS, "")

    private fun chaveBusca(texto: String) = semAcento(texto.lowercase().trim())

    /** Resolve uma palavra (ou frase de até 3 palavras) para código de seção. */
    fun resolverSecao(texto: String): String? = indiceApelidos[chaveBusca(texto)]

    /** Filtro de busca ao digitar: sigla, nome ou apelido contendo o texto. */
    fun combinaBusca(code: String, texto: String): Boolean {
        val q = chaveBusca(texto)
        if (q.isEmpty()) return true
        val s = porCodigo[code] ?: return false
        return s.code.lowercase().contains(q) ||
            semAcento(s.nome.lowercase()).contains(q) ||
            APELIDOS[code].orEmpty().any { it.contains(q) }
    }

    data class Sugestao(val apelido: String, val code: String)

    /** Sugestão "quis dizer...?" por distância de edição ≤ 2. */
    fun sugerirSecao(texto: String): Sugestao? {
        val alvo = chaveBusca(texto)
        if (alvo.length < 3) return null
        var melhor: Sugestao? = null
        var melhorD = 3
        for ((apelido, code) in indiceApelidos) {
            val d = levenshtein(alvo, apelido)
            if (d < melhorD) {
                melhorD = d
                melhor = Sugestao(apelido, code)
            }
        }
        return melhor
    }

    private fun levenshtein(a: String, b: String): Int {
        if (kotlin.math.abs(a.length - b.length) > 2) return 3
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                cur[j] = minOf(
                    prev[j] + 1,
                    cur[j - 1] + 1,
                    prev[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1,
                )
            }
            prev = cur
        }
        return prev[b.length]
    }

    // ── Bandeiras (FIFA ≠ ISO 3166 em vários casos, daí o mapa explícito) ──
    private val ISO = mapOf(
        "MEX" to "MX", "RSA" to "ZA", "KOR" to "KR", "CZE" to "CZ", "CAN" to "CA", "BIH" to "BA",
        "QAT" to "QA", "SUI" to "CH", "BRA" to "BR", "MAR" to "MA", "HAI" to "HT", "USA" to "US",
        "PAR" to "PY", "AUS" to "AU", "TUR" to "TR", "GER" to "DE", "CUW" to "CW", "CIV" to "CI",
        "ECU" to "EC", "NED" to "NL", "JPN" to "JP", "SWE" to "SE", "TUN" to "TN", "BEL" to "BE",
        "EGY" to "EG", "IRN" to "IR", "NZL" to "NZ", "ESP" to "ES", "CPV" to "CV", "KSA" to "SA",
        "URU" to "UY", "FRA" to "FR", "SEN" to "SN", "IRQ" to "IQ", "NOR" to "NO", "ARG" to "AR",
        "ALG" to "DZ", "AUT" to "AT", "JOR" to "JO", "POR" to "PT", "COD" to "CD", "UZB" to "UZ",
        "COL" to "CO", "CRO" to "HR", "GHA" to "GH", "PAN" to "PA",
    )

    private val BANDEIRAS_ESPECIAIS = mapOf(
        "SCO" to "🏴󠁧󠁢󠁳󠁣󠁴󠁿",
        "ENG" to "🏴󠁧󠁢󠁥󠁮󠁧󠁿",
        "S26" to "⭐", "FWC" to "🏆", "FM" to "🏛️", "CC" to "🥤",
    )

    fun bandeira(code: String): String {
        BANDEIRAS_ESPECIAIS[code]?.let { return it }
        val iso = ISO[code] ?: return "⚽"
        return buildString {
            for (c in iso) appendCodePoint(0x1F1E6 + (c - 'A'))
        }
    }
}
