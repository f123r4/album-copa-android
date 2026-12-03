package io.github.f123r4.albumcopa.ui.telas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.f123r4.albumcopa.core.Catalogo
import io.github.f123r4.albumcopa.core.Colecao
import io.github.f123r4.albumcopa.core.Colecoes
import io.github.f123r4.albumcopa.core.Secao
import io.github.f123r4.albumcopa.ui.theme.Cores

enum class Filtro(val rotulo: String) { TODAS("Todas"), FALTANTES("Só faltantes"), REPETIDAS("Só repetidas") }

private data class Figurinha(val code: String, val n: Int)

@Composable
fun AlbumTela(
    colecao: Colecao,
    aoMarcar: (String, Int) -> Unit,
    aoDefinir: (String, Int, Int) -> Unit,
    contentPadding: PaddingValues,
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODAS) }
    val abertos = remember { mutableStateMapOf("BRA" to true) }
    var ajustando by remember { mutableStateOf<Figurinha?>(null) }

    val buscando = busca.isNotBlank()
    fun visivel(code: String, n: Int): Boolean {
        val c = colecao.qtd(code, n)
        return when (filtro) {
            Filtro.TODAS -> true
            Filtro.FALTANTES -> c == 0
            Filtro.REPETIDAS -> c >= 2
        }
    }

    // grupo → seções que passam na busca e no filtro
    val grupos = Catalogo.GRUPOS.mapNotNull { g ->
        val secoes = Catalogo.SECOES.filter { s ->
            s.grupo == g && Catalogo.combinaBusca(s.code, busca) &&
                (filtro == Filtro.TODAS || (1..s.tam).any { visivel(s.code, it) })
        }
        if (secoes.isEmpty()) null else g to secoes
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 12.dp, end = 12.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            OutlinedTextField(
                value = busca,
                onValueChange = { busca = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(50),
                placeholder = { Text("Buscar time: sigla ou nome (ex.: BRA, holanda)") },
                trailingIcon = if (buscando) {
                    { TextButton(onClick = { busca = "" }) { Text("✕") } }
                } else null,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Filtro.entries.forEach { f ->
                    FilterChip(
                        selected = filtro == f,
                        onClick = { filtro = f },
                        label = { Text(f.rotulo) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cores.Gramado,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }
        item {
            Text(
                "Toque para marcar a figurinha; toque de novo para ajustar repetidas ou remover. Douradas = metalizadas.",
                fontSize = 13.sp, color = Cores.Cinza,
            )
        }
        if (grupos.isEmpty()) {
            item {
                Text(
                    if (buscando) "Nenhuma seleção encontrada para “${busca.trim()}”." else "Nada para mostrar com este filtro.",
                    Modifier.fillMaxWidth().padding(24.dp),
                    textAlign = TextAlign.Center, color = Cores.Cinza,
                )
            }
        }
        grupos.forEach { (g, secoes) ->
            item(key = "grupo-$g") {
                Column(Modifier.padding(top = 10.dp)) {
                    Text(
                        if (g == Catalogo.GRUPO_ESPECIAIS) "ESPECIAIS DO ÁLBUM" else "GRUPO $g",
                        fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, letterSpacing = 1.5.sp, color = Cores.Gramado,
                    )
                    HorizontalDivider(Modifier.padding(top = 4.dp), thickness = 2.dp, color = Cores.Gramado)
                }
            }
            items(secoes, key = { it.code }) { s ->
                val aberto = buscando || abertos[s.code] == true
                CartaoSecao(
                    secao = s,
                    colecao = colecao,
                    aberto = aberto,
                    numeros = (1..s.tam).filter { visivel(s.code, it) },
                    aoAlternar = { abertos[s.code] = !(abertos[s.code] ?: false) },
                    aoTocar = { n ->
                        if (colecao.qtd(s.code, n) == 0) aoMarcar(s.code, n) else ajustando = Figurinha(s.code, n)
                    },
                )
            }
        }
    }

    ajustando?.let { f ->
        PainelAjuste(
            code = f.code, n = f.n, qtd = colecao.qtd(f.code, f.n),
            aoDefinir = { aoDefinir(f.code, f.n, it) },
            aoFechar = { ajustando = null },
        )
    }
}

@Composable
private fun CartaoSecao(
    secao: Secao,
    colecao: Colecao,
    aberto: Boolean,
    numeros: List<Int>,
    aoAlternar: () -> Unit,
    aoTocar: (Int) -> Unit,
) {
    val st = Colecoes.estatisticasSecao(colecao, secao.code)
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Cores.Linha),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = if (aberto) "recolher" else "expandir", onClick = aoAlternar)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(Catalogo.bandeira(secao.code), fontSize = 18.sp)
            Text(
                (if (st.completa) "✓ " else "") + secao.code,
                fontWeight = FontWeight.ExtraBold, fontSize = 17.sp,
                color = if (st.completa) Cores.Verde else Cores.Tinta,
            )
            Text(secao.nome, Modifier.weight(1f), fontSize = 14.sp, color = Color(0xFF57523F), maxLines = 1)
            if (st.repetidas > 0) Text("${st.repetidas} rep", fontSize = 12.sp, color = Cores.Vermelho, fontWeight = FontWeight.Bold)
            Text(
                "${st.coladas}/${st.tam}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp,
                color = if (st.completa) Cores.Verde else Color(0xFF8A8471),
            )
            Text(if (aberto) "▾" else "▸", color = Color(0xFF8A8471))
        }
        if (aberto) {
            Column(
                Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                numeros.chunked(5).forEach { linha ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        linha.forEach { n ->
                            Celula(
                                code = secao.code, n = n, qtd = colecao.qtd(secao.code, n),
                                foil = Catalogo.ehFoil(secao.code, n),
                                modifier = Modifier.weight(1f),
                                aoTocar = { aoTocar(n) },
                            )
                        }
                        repeat(5 - linha.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Celula(code: String, n: Int, qtd: Int, foil: Boolean, modifier: Modifier, aoTocar: () -> Unit) {
    val forma = RoundedCornerShape(6.dp)
    val estado = when (qtd) {
        0 -> "não tenho"
        1 -> "tenho"
        else -> "tenho mais ${qtd - 1} repetida${if (qtd > 2) "s" else ""}"
    }
    val base = Modifier
        .fillMaxSize()
        .clip(forma)
        .clickable(role = Role.Button, onClick = aoTocar)
        .semantics {
            contentDescription = "$code $n${if (foil) ", metalizada" else ""}"
            stateDescription = estado
        }
    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.TopEnd) {
        val fundo = when {
            qtd == 0 -> base.border(2.dp, if (foil) Cores.OuroClaro else Cores.Linha, forma)
            foil -> base.background(Brush.linearGradient(listOf(Color(0xFFE8CE72), Cores.Ouro, Color(0xFFA87F14))))
            else -> base.background(Cores.Verde)
        }
        Box(fundo, contentAlignment = Alignment.Center) {
            Text(
                "$n", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp,
                color = when {
                    qtd == 0 && foil -> Color(0xFFB39A49)
                    qtd == 0 -> Color(0xFF9A937E)
                    foil -> Cores.OuroTexto
                    else -> Color.White
                },
            )
        }
        if (qtd >= 2) {
            Box(
                Modifier
                    .offset(x = 6.dp, y = (-6).dp)
                    .widthIn(min = 18.dp)
                    .height(18.dp)
                    .background(Cores.Vermelho, CircleShape)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("+${qtd - 1}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PainelAjuste(code: String, n: Int, qtd: Int, aoDefinir: (Int) -> Unit, aoFechar: () -> Unit) {
    ModalBottomSheet(onDismissRequest = aoFechar, containerColor = Color.White) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(Catalogo.bandeira(code), fontSize = 22.sp)
                Text("$code $n", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Gramado)
                Text(Catalogo.secao(code)?.nome.orEmpty(), fontSize = 14.sp, color = Cores.Cinza)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = { if (qtd <= 1) { aoDefinir(0); aoFechar() } else aoDefinir(qtd - 1) },
                    modifier = Modifier.size(56.dp).semantics { contentDescription = "uma a menos" },
                ) { Text("−", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold) }
                Text("$qtd", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.widthIn(min = 56.dp), textAlign = TextAlign.Center)
                FilledTonalIconButton(
                    onClick = { aoDefinir(qtd + 1) },
                    modifier = Modifier.size(56.dp).semantics { contentDescription = "uma a mais" },
                ) { Text("+", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold) }
            }
            Text(
                if (qtd <= 1) "tenho, sem repetidas" else "tenho + ${qtd - 1} repetida${if (qtd > 2) "s" else ""}",
                Modifier.fillMaxWidth().padding(bottom = 14.dp),
                textAlign = TextAlign.Center, fontSize = 13.sp, color = Cores.Cinza,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { aoDefinir(0); aoFechar() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDECEA), contentColor = Cores.Vermelho),
                ) { Text("Remover tudo", fontWeight = FontWeight.ExtraBold) }
                Button(onClick = aoFechar, modifier = Modifier.weight(1.4f).height(48.dp)) {
                    Text("OK", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
