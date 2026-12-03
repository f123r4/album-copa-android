package io.github.f123r4.albumcopa.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.f123r4.albumcopa.core.Estatisticas
import io.github.f123r4.albumcopa.ui.theme.Cores

@Composable
fun Cabecalho(st: Estatisticas) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Cores.GramadoEscuro, Cores.Gramado)))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("MEU ÁLBUM · COPA 2026", color = Cores.Papel, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("${st.pct}%", color = Cores.OuroClaro, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { st.coladas.toFloat() / st.total },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .semantics { contentDescription = "${st.pct}% do álbum completo" },
            color = Cores.Ouro,
            trackColor = Color.White.copy(alpha = 0.15f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("${st.coladas}/${st.total} coladas", color = Cores.Papel, fontSize = 13.sp)
            Text("faltam ${st.faltantes}", color = Cores.Papel.copy(alpha = 0.85f), fontSize = 13.sp)
            Text("repetidas ${st.repetidas}", color = Color(0xFFFFB4A8), fontSize = 13.sp)
        }
    }
}
