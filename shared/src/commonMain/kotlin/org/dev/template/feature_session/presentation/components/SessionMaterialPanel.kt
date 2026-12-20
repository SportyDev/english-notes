package org.dev.template.feature_session.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.Copy
import compose.icons.feathericons.ExternalLink
import compose.icons.feathericons.MessageSquare
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.feature_plan.domain.ActivityType
import org.dev.template.feature_plan.domain.StudyActivityItem

@Composable
fun SessionMaterialPanel(
    activity: StudyActivityItem,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    var copiedPrompt by remember(activity.id) { mutableStateOf(false) }

    val defaultPrompt = remember(activity.id) {
        activity.aiPrompt.ifBlank {
            when (activity.type) {
                ActivityType.SPEAKING_AI ->
                    "Act as a friendly B1 English speaking partner. Let's do a roleplay about '${activity.title}' for ${activity.durationMinutes} minutes. Ask one question at a time and correct my mistakes gently at the end."

                ActivityType.GRAMMAR ->
                    "Act as an English tutor. Give me 5 practical sentences to practice '${activity.title}' and explain any mistakes I make."

                ActivityType.WRITING ->
                    "Act as an English writing coach. I will paste a short text about '${activity.title}'. Please correct grammar, naturalness, and explain the key improvements."

                else ->
                    "Act as an English tutor. Help me practice '${activity.title}' with 3 short follow-up questions."
            }
        }
    }

    val guideText = remember(activity.id) {
        when (activity.type) {
            ActivityType.GRAMMAR ->
                "1. Repasa la regla principal y anota 3 ejemplos propios en 'Mis Apuntes'.\n2. Si quieres practicar más, copia el prompt para pedir ejercicios a tu IA."

            ActivityType.READING ->
                "1. Abre un artículo real sobre este tema (BBC, Aeon, Medium o documentación).\n2. Guarda palabras o phrasal verbs nuevos desde '+ Vocabulario'.\n3. Escribe un resumen corto en inglés en tus apuntes."

            ActivityType.LISTENING, ActivityType.SHADOWING ->
                "1. Abre el video o podcast en YouTube.\n2. Escucha primero para captar la idea general y luego repite en voz alta (shadowing).\n3. Apunta expresiones naturales que escuches."

            ActivityType.WRITING ->
                "1. Redacta un texto de 80 a 120 palabras sobre este tema en 'Mis Apuntes'.\n2. Al terminar, pulsa 'Copiar para corregir con IA' para recibir feedback."

            ActivityType.VOCABULARY ->
                "1. Investiga o repasa 5 a 8 palabras y phrasal verbs relacionados con este tema.\n2. Usa el botón '+ Vocabulario' para guardarlos en tu banco con un ejemplo propio."

            ActivityType.SPEAKING_AI ->
                "1. Copia el prompt de abajo y pégalo en ChatGPT o Gemini (modo voz o chat).\n2. Mantén la conversación durante el bloque y anota en 'Mis Apuntes' las correcciones que te haga."
        }
    }

    GlassCard(
        cornerRadius = 18.dp,
        strong = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado del material
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(secondary)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activity.type.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0E2A35)
                        )
                    }
                    Text(
                        text = "${activity.durationMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Botón de recurso externo para Reading / Listening / Shadowing
            if (activity.type in listOf(ActivityType.READING, ActivityType.LISTENING, ActivityType.SHADOWING)) {
                val isVideo = activity.type == ActivityType.LISTENING || activity.type == ActivityType.SHADOWING
                val queryEncoded = activity.title.trim().replace(" ", "+")
                val targetUrl = if (isVideo) {
                    "https://www.youtube.com/results?search_query=english+$queryEncoded"
                } else {
                    "https://www.google.com/search?q=english+article+$queryEncoded"
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF061219).copy(alpha = 0.60f))
                        .border(1.dp, secondary.copy(alpha = 0.60f), RoundedCornerShape(12.dp))
                        .clickable { runCatching { uriHandler.openUri(targetUrl) } }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = FeatherIcons.ExternalLink,
                        contentDescription = null,
                        tint = secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isVideo) "Buscar en YouTube" else "Buscar artículo en la web",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            // Guía de trabajo del bloque
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF061219).copy(alpha = 0.52f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Guía de esta sesión",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = secondary
                )
                Text(
                    text = guideText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Bloque de Prompt IA (protagonista en Speaking, compacto en los demás)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF061219).copy(alpha = 0.58f))
                    .border(1.dp, tertiary.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = FeatherIcons.MessageSquare,
                        contentDescription = null,
                        tint = tertiary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (activity.type == ActivityType.SPEAKING_AI) "Prompt para Speaking con IA" else "Práctica guiada con IA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Text(
                    text = defaultPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (copiedPrompt) tertiary else Color.White.copy(alpha = 0.10f))
                            .border(1.dp, tertiary.copy(alpha = 0.70f), RoundedCornerShape(10.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(defaultPrompt))
                                copiedPrompt = true
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (copiedPrompt) FeatherIcons.Check else FeatherIcons.Copy,
                            contentDescription = null,
                            tint = if (copiedPrompt) Color(0xFF0E2A35) else tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (copiedPrompt) "Prompt copiado" else "Copiar Prompt IA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (copiedPrompt) Color(0xFF0E2A35) else Color.White
                        )
                    }
                }
            }
        }
    }
}
