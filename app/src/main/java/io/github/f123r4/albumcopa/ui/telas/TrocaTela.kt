package io.github.f123r4.albumcopa.ui.telas

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.f123r4.albumcopa.core.Catalogo
import io.github.f123r4.albumcopa.core.Colecao
import io.github.f123r4.albumcopa.core.Troca
import io.github.f123r4.albumcopa.ui.theme.Cores

@Composable
fun TrocaTela(
    colecao: Colecao,
    aoRestaurar: (Colecao) -> Unit,
    avisar: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val minhaLista = remember(colecao) { Troca.serializar(colecao) }
    var textoAmigo by rememberSaveable { mutableStateOf("") }
    var modoBackup by rememberSaveable { mutableStateOf(false) }
    var resultado by remember { mutableStateOf<Troca.Leitura<Troca.Cruzamento>?>(null) }
    var restauroPendente by remember { mutableStateOf<Colecao?>(null) }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Cartao {
            Titulo("1 · MINHA LISTA")
            Text(
                "Pronta para o grupo do WhatsApp. Este texto também é o seu backup completo: guarde uma cópia de vez em quando.",
                fontSize = 13.sp, color = Cores.Cinza,
            )
            OutlinedTextField(
                value = minhaLista,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { copiar(context, minhaLista); avisar("Lista copiada!") },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("Copiar", fontWeight = FontWeight.ExtraBold) }
                Box(Modifier.weight(1.4f)) {
                    BotaoLargo("Compartilhar") { compartilhar(context, minhaLista) }
                }
            }
        }

        Cartao {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("Cruzar com amigo", "Restaurar backup").forEachIndexed { i, rotulo ->
                    SegmentedButton(
                        selected = modoBackup == (i == 1),
                        onClick = { modoBackup = i == 1; resultado = null },
                        shape = SegmentedButtonDefaults.itemShape(i, 2),
                    ) { Text(rotulo, fontSize = 13.sp) }
                }
            }
            Text(
                if (modoBackup) "Cole aqui um backup seu (a lista completa) para restaurar a coleção neste aparelho."
                else "Cole a lista que o amigo mandou e veja a troca na hora.",
                fontSize = 13.sp, color = Cores.Cinza,
            )
            OutlinedTextField(
                value = textoAmigo,
                onValueChange = { textoAmigo = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                placeholder = {
                    Text("FALTAM:\nBRA: 3 7 12-14\nREPETIDAS:\nARG: 5 9x2", fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                },
            )
            BotaoLargo(
                if (modoBackup) "Restaurar coleção" else "Ver troca possível",
                fundo = Cores.Ouro, conteudo = Cores.OuroTexto, enabled = textoAmigo.isNotBlank(),
            ) {
                if (modoBackup) {
                    when (val r = Troca.restaurar(textoAmigo)) {
                        is Troca.Leitura.Erro -> avisar(r.motivo)
                        is Troca.Leitura.Ok -> restauroPendente = r.valor
                    }
                } else {
                    resultado = Troca.cruzar(colecao, textoAmigo)
                }
            }

            when (val r = resultado) {
                null -> {}
                is Troca.Leitura.Erro -> Text("Não consegui ler: ${r.motivo}.", color = Cores.Vermelho, fontSize = 13.sp)
                is Troca.Leitura.Ok -> {
                    val c = r.valor
                    ListaTroca("VOCÊ PODE DAR (${c.dou.size})", Cores.Verde, c.dou,
                        "Nenhuma repetida sua está nas faltantes dele.")
                    ListaTroca("ELE PODE TE DAR (${c.recebo.size})", Cores.Vermelho, c.recebo,
                        "Nenhuma repetida dele está entre as suas faltantes.")
                    if (c.dou.isNotEmpty() || c.recebo.isNotEmpty()) {
                        BotaoLargo("Compartilhar proposta de troca", fundo = Cores.Verde) {
                            compartilhar(context, Troca.gerarProposta(c))
                        }
                    }
                    if (c.avisos.isNotEmpty()) {
                        Text("Avisos: ${c.avisos.joinToString(" · ")}", fontSize = 12.sp, color = Cores.Cinza)
                    }
                }
            }
        }
    }

    restauroPendente?.let { nova ->
        AlertDialog(
            onDismissRequest = { restauroPendente = null },
            title = { Text("Substituir coleção?", color = Cores.Vermelho, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("O backup colado vai substituir tudo que está marcado neste aparelho. Essa ação não pode ser desfeita.")
            },
            confirmButton = {
                TextButton(onClick = {
                    aoRestaurar(nova)
                    restauroPendente = null
                    textoAmigo = ""
                    avisar("Coleção restaurada!")
                }) { Text("Substituir", color = Cores.Vermelho, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { restauroPendente = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ListaTroca(titulo: String, cor: Color, itens: List<Troca.Item>, vazio: String) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(cor))
        Column(Modifier.padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, fontWeight = FontWeight.ExtraBold, color = cor, fontSize = 15.sp)
            if (itens.isEmpty()) Text(vazio, fontSize = 13.sp, color = Cores.Cinza)
            Troca.agrupar(itens).forEach { (code, ns) ->
                Text("${Catalogo.bandeira(code)} $code: ${ns.joinToString(", ")}", fontSize = 14.sp)
            }
        }
    }
}

private fun copiar(context: Context, texto: String) {
    val cm = context.getSystemService(ClipboardManager::class.java)
    cm.setPrimaryClip(ClipData.newPlainText("Álbum Copa 2026", texto))
}

/** Abre a folha de compartilhamento do Android (WhatsApp, Telegram, e-mail...). */
private fun compartilhar(context: Context, texto: String) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(envio, "Enviar lista"))
}
