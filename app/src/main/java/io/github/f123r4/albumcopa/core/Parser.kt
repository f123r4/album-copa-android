package io.github.f123r4.albumcopa.core

/**
 * Interpreta texto livre ("BRA 3 7 12", "alemanha completo menos 5 9",
 * "ARG 7x2", "remover BRA 7") e devolve operações sobre a coleção.
 *
 * Semântica:
 *  - número solto            → ENSURE (c = max(c, 1))
 *  - NxQ                     → SET c = 1 + Q (define, não soma)
 *  - número repetido na linha→ SET c = ocorrências ("7 7" = tenho + 1 repetida)
 *  - "completo [menos ...]"  → ENSURE em todos, com exceções
 *  - "falta ..."             → ENSURE em todos menos os citados
 *  - prefixo "remover/tirar" → números soltos da linha viram DEC
 *  - seção e modo remover valem até o fim da linha; cada linha recomeça do zero.
 */
object Parser {

    data class Resultado(val ops: List<Op>, val avisos: List<String>)

    private val NUMEROS_EXTENSO = mapOf(
        "um" to 1, "uma" to 1, "dois" to 2, "duas" to 2, "tres" to 3, "quatro" to 4, "cinco" to 5,
        "seis" to 6, "sete" to 7, "oito" to 8, "nove" to 9, "dez" to 10, "onze" to 11, "doze" to 12,
        "treze" to 13, "quatorze" to 14, "catorze" to 14, "quinze" to 15, "dezesseis" to 16,
        "dezessete" to 17, "dezoito" to 18, "dezenove" to 19, "vinte" to 20,
    )

    private val KW_REMOVER = setOf("remover", "tirar", "remove", "tira")
    private val KW_COMPLETO = setOf("completo", "completa", "fechado", "fechada")
    private val KW_MENOS = setOf("menos", "exceto", "sem")
    private val KW_FALTA = setOf("falta", "faltam", "faltando")
    private val KW_ATE = setOf("a", "ate", "-")

    private val RE_NUM = Regex("^\\d+$")
    private val RE_NXQ = Regex("^\\d+x\\d+$")

    private fun ehNumero(t: String) = RE_NUM.matches(t)
    private fun ehNxQ(t: String) = RE_NXQ.matches(t)

    fun normalizar(texto: String): String {
        var t = Catalogo.semAcento(texto.lowercase())
        t = t.replace(Regex("(\\d)\\s*-\\s*(\\d)"), "$1 - $2")
        t = t.replace(Regex("[,;]"), " ")
        t = t.replace(Regex("\\b[a-z]+\\b")) { m -> NUMEROS_EXTENSO[m.value]?.toString() ?: m.value }
        t = t.replace(Regex("(\\d)\\s*x\\s*(\\d)"), "$1x$2")
        return t.replace(Regex("[ \\t]+"), " ").trim()
    }

    private class Item(val code: String, val n: Int) {
        var ocorrencias = 0
        var setValor: Int? = null
        var dec = false
    }

    /** Tenta ler uma seção de 1 a 3 palavras ("costa do marfim"). */
    private fun lerSecao(tokens: List<String>, i: Int): Pair<String, Int>? {
        for (len in minOf(3, tokens.size - i) downTo 1) {
            val cand = tokens.subList(i, i + len).joinToString(" ")
            Catalogo.resolverSecao(cand)?.let { return it to len }
        }
        return null
    }

    fun parse(texto: String): Resultado {
        val avisos = mutableListOf<String>()
        val itens = LinkedHashMap<String, Item>()

        fun registrar(code: String, n: Int, tipo: String, valor: Int = 0) {
            val s = Catalogo.secao(code)!!
            if (n < 1 || n > s.tam) {
                avisos += "\"$code $n\" ignorado (essa seção vai de 1 a ${s.tam})"
                return
            }
            val it = itens.getOrPut(Colecao.chave(code, n)) { Item(code, n) }
            when (tipo) {
                "num" -> it.ocorrencias++
                "set" -> it.setValor = valor
                "dec" -> it.dec = true
            }
        }

        for (linhaBruta in texto.split('\n')) {
            var secaoAtual: String? = null
            var modoRemover = false
            val tokens = normalizar(linhaBruta).split(' ').filter { it.isNotEmpty() }
            var i = 0
            if (i < tokens.size && tokens[i] in KW_REMOVER) {
                modoRemover = true
                i++
            }

            while (i < tokens.size) {
                val tok = tokens[i]

                // 1) NxQ
                if (ehNxQ(tok)) {
                    val (n, q) = tok.split('x').map { it.toInt() }
                    when {
                        secaoAtual == null -> avisos += "números sem seleção: $tok"
                        modoRemover -> avisos += "\"$tok\" ignorado (no modo remover só valem números soltos)"
                        else -> registrar(secaoAtual, n, "set", 1 + q)
                    }
                    i++
                    continue
                }

                // 2) número, possivelmente início de intervalo "3 a 8"
                if (ehNumero(tok)) {
                    val sec = secaoAtual
                    if (sec == null) {
                        val orfaos = mutableListOf<String>()
                        while (i < tokens.size && (ehNumero(tokens[i]) || tokens[i] in KW_ATE || tokens[i] == "e")) {
                            if (ehNumero(tokens[i])) orfaos += tokens[i]
                            i++
                        }
                        avisos += "números sem seleção: ${orfaos.joinToString(", ")}"
                        continue
                    }
                    val tipo = if (modoRemover) "dec" else "num"
                    val ini = tok.toInt()
                    if (i + 2 < tokens.size && tokens[i + 1] in KW_ATE && ehNumero(tokens[i + 2])) {
                        val fim = tokens[i + 2].toInt()
                        if (fim < ini) avisos += "intervalo invertido \"$ini a $fim\" ignorado"
                        else for (n in ini..fim) registrar(sec, n, tipo)
                        i += 3
                        continue
                    }
                    registrar(sec, ini, tipo)
                    i++
                    continue
                }

                // 3) conector "e"
                if (tok == "e") { i++; continue }

                // 4) "completo [menos ...]" e "falta ..."
                if (tok in KW_COMPLETO || tok in KW_FALTA) {
                    val sec = secaoAtual
                    i++
                    if (sec == null) { avisos += "\"$tok\" sem seleção antes"; continue }
                    if (modoRemover) { avisos += "\"$tok\" ignorado no modo remover"; continue }
                    // "completo" só lê exceções depois de "menos"; "falta" lê direto
                    val leExcecoes = tok in KW_FALTA || (i < tokens.size && tokens[i] in KW_MENOS)
                    if (tok in KW_COMPLETO && leExcecoes) i++
                    val excecoes = mutableSetOf<Int>()
                    if (leExcecoes) {
                        while (i < tokens.size && (ehNumero(tokens[i]) || tokens[i] == "e")) {
                            if (ehNumero(tokens[i])) excecoes += tokens[i].toInt()
                            i++
                        }
                    }
                    for (n in 1..Catalogo.secao(sec)!!.tam) if (n !in excecoes) registrar(sec, n, "num")
                    continue
                }

                // 5) seção de 1 a 3 palavras
                val lida = lerSecao(tokens, i)
                if (lida != null) {
                    secaoAtual = lida.first
                    i += lida.second
                    continue
                }

                // 6) palavra desconhecida: quebra a seção vigente e captura os números seguintes
                val capturados = mutableListOf<String>()
                i++
                while (i < tokens.size && (ehNumero(tokens[i]) || ehNxQ(tokens[i]) || tokens[i] == "e")) {
                    if (tokens[i] != "e") capturados += tokens[i]
                    i++
                }
                val sug = Catalogo.sugerirSecao(tok)
                avisos += buildString {
                    append("\"$tok\" não é uma seleção")
                    if (sug != null) append(" — quis dizer ${sug.apelido.uppercase()} (${sug.code})?")
                    if (capturados.isNotEmpty()) append(" (ignorados: ${capturados.joinToString(", ")})")
                }
                secaoAtual = null
            }
        }

        val ordem = Catalogo.SECOES.withIndex().associate { it.value.code to it.index }
        val ops = itens.values.mapNotNull { it ->
            when {
                it.dec -> Op(it.code, it.n, TipoOp.DEC)
                it.setValor != null -> Op(it.code, it.n, TipoOp.SET, it.setValor!!)
                it.ocorrencias > 1 -> Op(it.code, it.n, TipoOp.SET, it.ocorrencias)
                it.ocorrencias == 1 -> Op(it.code, it.n, TipoOp.ENSURE)
                else -> null
            }
        }.sortedWith(compareBy({ ordem[it.code] }, { it.n }))

        return Resultado(ops, avisos)
    }
}
