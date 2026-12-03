package io.github.f123r4.albumcopa.core

/**
 * Lista FALTAM/REPETIDAS: o texto que circula nos grupos de WhatsApp e que
 * também serve de backup completo da coleção.
 *
 *   ⚽ Álbum Copa 2026 — 612/999 (61%)
 *   FALTAM (387):
 *   BRA: 3 7 12-15
 *   REPETIDAS (41):
 *   ARG: 5 9x2
 *
 * Uma seção por linha; intervalos "a-b"; repetidas com sufixo xQ quando Q > 1.
 * Linhas desconhecidas viram aviso, nunca quebram a leitura.
 */
object Troca {

    data class Item(val code: String, val n: Int, val qtd: Int)

    data class Lista(
        val faltam: Set<String>,
        val repetidas: Map<String, Int>,
        val avisos: List<String>,
    )

    data class Cruzamento(
        val dou: List<Item>,
        val recebo: List<Item>,
        val avisos: List<String>,
    )

    sealed interface Leitura<out T> {
        data class Ok<T>(val valor: T, val avisos: List<String>) : Leitura<T>
        data class Erro(val motivo: String) : Leitura<Nothing>
    }

    /** [1,2,3,7,9,10] → "1-3 7 9 10" (pares viram dois números, que é mais legível). */
    fun compactar(nums: List<Int>): String {
        if (nums.isEmpty()) return ""
        val out = mutableListOf<String>()
        var ini = nums[0]
        var fim = nums[0]
        fun fechar() {
            out += when (fim) {
                ini -> "$ini"
                ini + 1 -> "$ini $fim"
                else -> "$ini-$fim"
            }
        }
        for (n in nums.drop(1)) {
            if (n == fim + 1) { fim = n; continue }
            fechar()
            ini = n; fim = n
        }
        fechar()
        return out.joinToString(" ")
    }

    fun serializar(colecao: Colecao, titulo: String = "⚽ Álbum Copa 2026"): String {
        val st = Colecoes.estatisticas(colecao)
        val faltam = mutableListOf<String>()
        val reps = mutableListOf<String>()
        for (s in Catalogo.SECOES) {
            val f = mutableListOf<Int>()
            val r = mutableListOf<String>()
            for (n in 1..s.tam) {
                val c = colecao.qtd(s.code, n)
                if (c == 0) f += n
                if (c >= 2) r += if (c == 2) "$n" else "${n}x${c - 1}"
            }
            if (f.isNotEmpty()) faltam += "${s.code}: ${compactar(f)}"
            if (r.isNotEmpty()) reps += "${s.code}: ${r.joinToString(" ")}"
        }
        return listOf(
            "$titulo — ${st.coladas}/${st.total} (${st.pct}%)",
            "FALTAM (${st.faltantes}):",
            if (faltam.isEmpty()) "nenhuma 🎉" else faltam.joinToString("\n"),
            "REPETIDAS (${st.repetidas}):",
            if (reps.isEmpty()) "nenhuma" else reps.joinToString("\n"),
        ).joinToString("\n")
    }

    private val RE_LINHA = Regex("^([A-Za-z0-9]{2,6})\\s*:\\s*(.+)$")
    private val RE_INTERVALO = Regex("^(\\d+)-(\\d+)$")
    private val RE_ITEM = Regex("^(\\d+)(?:x(\\d+))?$")
    private val RE_FALTA = Regex("FALTA", RegexOption.IGNORE_CASE)
    private val RE_REPETID = Regex("REPETID", RegexOption.IGNORE_CASE)

    /** Leitura tolerante de uma lista (minha ou de um amigo). */
    fun interpretarLista(texto: String): Lista {
        val faltam = mutableSetOf<String>()
        val repetidas = mutableMapOf<String, Int>()
        val avisos = mutableListOf<String>()
        var modo: Char? = null // 'f' | 'r'

        for (bruta in texto.split('\n')) {
            val linha = bruta.trim()
            if (linha.isEmpty()) continue
            if (RE_REPETID.containsMatchIn(linha)) { modo = 'r'; continue }
            if (RE_FALTA.containsMatchIn(linha)) { modo = 'f'; continue }

            val m = RE_LINHA.find(linha)
            if (m == null) {
                // cabeçalhos, emoji e conversa de WhatsApp: ignora; só avisa se parecer dado
                if (modo != null && linha.any { it.isDigit() } && !linha.contains("nenhuma", ignoreCase = true))
                    avisos += "linha não reconhecida: \"${linha.take(40)}\""
                continue
            }
            if (modo == null) { avisos += "dados antes de FALTAM/REPETIDAS: \"${linha.take(30)}\""; continue }
            val code = m.groupValues[1].uppercase()
            val s = Catalogo.secao(code)
            if (s == null) { avisos += "seção desconhecida \"$code\" ignorada"; continue }

            fun marcar(n: Int, q: Int) {
                val k = Colecao.chave(code, n)
                if (modo == 'f') faltam += k else repetidas[k] = (repetidas[k] ?: 0) + q
            }

            for (tok in m.groupValues[2].split(Regex("[\\s,;]+")).filter { it.isNotEmpty() }) {
                val intervalo = RE_INTERVALO.find(tok)
                val item = RE_ITEM.find(tok)
                when {
                    intervalo != null -> {
                        val (a, b) = intervalo.destructured
                        for (n in a.toInt()..b.toInt()) if (n in 1..s.tam) marcar(n, 1)
                    }
                    item == null -> avisos += "item \"$tok\" em $code ignorado"
                    else -> {
                        val n = item.groupValues[1].toInt()
                        if (n !in 1..s.tam) avisos += "$code $n fora do intervalo (1-${s.tam})"
                        else marcar(n, item.groupValues[2].toIntOrNull() ?: 1)
                    }
                }
            }
        }
        return Lista(faltam, repetidas, avisos)
    }

    /**
     * Minha coleção × lista do amigo.
     * dou: minhas repetidas que ele não tem · recebo: o que me falta e ele tem repetido.
     */
    fun cruzar(colecao: Colecao, textoAmigo: String): Leitura<Cruzamento> {
        val amigo = interpretarLista(textoAmigo)
        if (amigo.faltam.isEmpty() && amigo.repetidas.isEmpty())
            return Leitura.Erro("lista vazia ou em formato não reconhecido")
        val dou = mutableListOf<Item>()
        val recebo = mutableListOf<Item>()
        for (s in Catalogo.SECOES) for (n in 1..s.tam) {
            val k = Colecao.chave(s.code, n)
            val meu = colecao.qtd(s.code, n)
            if (meu >= 2 && k in amigo.faltam) dou += Item(s.code, n, meu - 1)
            if (meu == 0 && k in amigo.repetidas) recebo += Item(s.code, n, amigo.repetidas.getValue(k))
        }
        return Leitura.Ok(Cruzamento(dou, recebo, amigo.avisos), amigo.avisos)
    }

    /** Agrupa itens por seção, na ordem do álbum: [("BRA", [3, 7]), ...]. */
    fun agrupar(itens: List<Item>): List<Pair<String, List<Int>>> =
        itens.groupBy { it.code }.map { (code, lista) -> code to lista.map { it.n } }

    fun gerarProposta(c: Cruzamento, titulo: String = "🤝 Proposta de troca — Copa 2026"): String {
        fun porSecao(itens: List<Item>) =
            agrupar(itens).joinToString("\n") { (code, ns) -> "$code: ${compactar(ns)}" }
        return listOf(
            titulo,
            "EU TE DOU (${c.dou.size}):",
            if (c.dou.isEmpty()) "nada desta vez" else porSecao(c.dou),
            "VOCÊ ME DÁ (${c.recebo.size}):",
            if (c.recebo.isEmpty()) "nada desta vez" else porSecao(c.recebo),
        ).joinToString("\n")
    }

    /**
     * A lista serializada é o backup completo: o que não está em FALTAM existe
     * (c = 1) e REPETIDAS soma os extras (c = 1 + Q). Sem FALTAM não dá para
     * saber o que existe, então o texto é recusado.
     */
    fun restaurar(texto: String): Leitura<Colecao> {
        if (!RE_FALTA.containsMatchIn(texto))
            return Leitura.Erro("backup inválido: seção FALTAM ausente")
        val lista = interpretarLista(texto)
        val counts = mutableMapOf<String, Int>()
        for (s in Catalogo.SECOES) for (n in 1..s.tam) {
            val k = Colecao.chave(s.code, n)
            if (k in lista.faltam) continue
            counts[k] = 1 + (lista.repetidas[k] ?: 0)
        }
        return Leitura.Ok(Colecao(counts), lista.avisos)
    }
}
