package io.github.f123r4.albumcopa.ui.telas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.f123r4.albumcopa.core.Catalogo
import io.github.f123r4.albumcopa.core.Colecao
import io.github.f123r4.albumcopa.core.Colecoes
import io.github.f123r4.albumcopa.core.Mudanca
import io.github.f123r4.albumcopa.core.Op
import io.github.f123r4.albumcopa.core.Parser
import io.github.f123r4.albumcopa.ui.theme.Cores

private class Pendente(val ops: List<Op>, val avisos: List<String>, val mudancas: List<Mudanca>)

@Composable
fun AdicionarTela(
    colecao: Colecao,
    aoAplicar: (List<Op>) -> Unit,
    avisar: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    var texto by rememberSaveable { mutableStateOf("") }
    var pendente by remember { mutableStateOf<Pendente?>(null) }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Cartao {
            Titulo("ADICIONAR EM LOTE")
            Text(
                "Digite ou use o microfone do teclado para ditar. Nada é gravado sem a sua confirmação.",
                fontSize = 13.sp, color = Cores.Cinza,
            )
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                placeholder = {
                    Text(
                        "Exemplos:\nBRA 3 7 12\nalemanha completo menos 5 9\nARG 7x2 (repetidas)\nremover BRA 7",
                        fontFamily = FontFamily.Monospace, fontSize = 14.sp,
                    )
                },
            )
            BotaoLargo("Interpretar", enabled = texto.isNotBlank()) {
                val r = Parser.parse(texto)
                val mudancas = Colecoes.aplicar(colecao, r.ops).mudancas // simulação, só para o diff
                pendente = Pendente(r.ops, r.avisos, mudancas)
            }
        }
        Cartao {
            Titulo("O QUE O APP ENTENDE", 15)
            Text(
                "Números soltos (\"BRA 3 7\"), intervalos (\"3 a 8\"), seleção completa com exceções " +
                    "(\"brasil completo menos 5 9\"), o inverso (\"POR falta 1 20\"), repetidas explícitas " +
                    "(\"7x2\" = tenho + 2 repetidas) e remoção (\"remover BRA 7\"). Nomes em português " +
                    "funcionam: holanda, eua, coreia, costa do marfim…",
                fontSize = 13.sp, color = Cores.Cinza, lineHeight = 20.sp,
            )
        }
    }

    pendente?.let { p ->
        Confirmacao(
            mudancas = p.mudancas,
            avisos = p.avisos,
            aoConfirmar = {
                aoAplicar(p.ops)
                val n = p.mudancas.count { it.mudou }
                avisar(if (n == 1) "1 figurinha atualizada!" else "$n figurinhas atualizadas!")
                pendente = null
                texto = ""
            },
            aoEditar = { pendente = null },
        )
    }
}

private fun rotulo(m: Mudanca): String = when {
    !m.mudou -> "${m.n} (já tinha, sem mudança)"
    m.antes == 0 && m.depois == 1 -> "${m.n} (nova)"
    m.depois > 1 -> "${m.n} (tenho + ${m.depois - 1} repetida${if (m.depois > 2) "s" else ""})"
    else -> "${m.n} (${m.antes} → ${m.depois})"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Confirmacao(
    mudancas: List<Mudanca>,
    avisos: List<String>,
    aoConfirmar: () -> Unit,
    aoEditar: () -> Unit,
) {
    val escreve = mudancas.count { it.mudou }
    ModalBottomSheet(
        onDismissRequest = aoEditar,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = Color.White,
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(
                "VOU APLICAR " + when (escreve) {
                    0 -> "(nada muda)"
                    1 -> "(1 mudança)"
                    else -> "($escreve mudanças)"
                },
                fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Cores.Gramado,
            )
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (mudancas.isEmpty()) Text("Nada foi reconhecido para aplicar.", color = Cores.Cinza)
                mudancas.groupBy { it.code }.forEach { (code, ms) ->
                    Column {
                        Text(
                            "${Catalogo.bandeira(code)} $code  ${Catalogo.secao(code)?.nome.orEmpty()}",
                            fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        )
                        Text(ms.joinToString(" · ", transform = ::rotulo), fontSize = 14.sp)
                    }
                }
                if (avisos.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E9)),
                        border = BorderStroke(1.dp, Cores.OuroClaro),
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("Avisos:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            avisos.forEach { Text("• $it", fontSize = 13.sp) }
                        }
                    }
                }
            }
            Row(
                Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = aoEditar,
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cores.OuroClaro, contentColor = Cores.OuroTexto),
                ) { Text("Editar", fontWeight = FontWeight.ExtraBold) }
                Button(
                    onClick = aoConfirmar,
                    enabled = escreve > 0,
                    modifier = Modifier.weight(1.4f).height(48.dp),
                ) { Text("Confirmar", fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}

// ── peças reaproveitadas pelas telas ──

@Composable
fun Cartao(conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Cores.Linha),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = conteudo)
    }
}

@Composable
fun Titulo(texto: String, tamanho: Int = 18, cor: Color = Cores.Gramado) {
    Text(texto, fontSize = tamanho.sp, fontWeight = FontWeight.ExtraBold, color = cor)
}

@Composable
fun BotaoLargo(
    texto: String,
    fundo: Color = Cores.Gramado,
    conteudo: Color = Color.White,
    enabled: Boolean = true,
    aoClicar: () -> Unit,
) {
    Button(
        onClick = aoClicar,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = fundo, contentColor = conteudo),
    ) { Text(texto, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp) }
}
