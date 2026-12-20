package org.dev.template.feature_session.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.Copy
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Save
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.feature_session.domain.QuickVocabType

@Composable
fun SessionNotesPanel(
    activityTitle: String,
    notes: String,
    onNotesChange: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onSaveQuickVocab: (term: String, meaning: String, type: QuickVocabType, example: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    var isPreviewMode by remember { mutableStateOf(false) }
    var showQuickVocab by remember { mutableStateOf(false) }
    var copiedForAi by remember { mutableStateOf(false) }
    var savedFeedback by remember { mutableStateOf(false) }

    // Estados de captura rápida de vocabulario
    var vocabTerm by remember { mutableStateOf("") }
    var vocabMeaning by remember { mutableStateOf("") }
    var vocabType by remember { mutableStateOf(QuickVocabType.WORD) }

    fun appendSnippet(snippet: String) {
        val prefix = if (notes.isEmpty() || notes.endsWith("\n")) "" else "\n"
        onNotesChange(notes + prefix + snippet)
    }

    GlassCard(
        cornerRadius = 18.dp,
        strong = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Mis Apuntes + botón + Vocabulario
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mis Apuntes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (showQuickVocab) secondary else Color(0xFF061219).copy(alpha = 0.60f))
                        .border(1.dp, secondary.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .clickable { showQuickVocab = !showQuickVocab }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = FeatherIcons.Plus,
                        contentDescription = null,
                        tint = if (showQuickVocab) Color(0xFF0E2A35) else secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Vocabulario",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (showQuickVocab) Color(0xFF0E2A35) else Color.White
                    )
                }
            }

            // Panel desplegable de captura rápida de Palabra / Phrasal Verb
            AnimatedVisibility(visible = showQuickVocab) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF061219).copy(alpha = 0.72f))
                        .border(1.dp, secondary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuickVocabType.entries.forEach { t ->
                            val selected = t == vocabType
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) secondary else Color.White.copy(alpha = 0.08f))
                                    .clickable { vocabType = t }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = t.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color(0xFF0E2A35) else Color.White
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = vocabTerm,
                        onValueChange = { vocabTerm = it },
                        placeholder = { Text("Ej. look forward to") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = vocabMeaning,
                        onValueChange = { vocabMeaning = it },
                        placeholder = { Text("Significado o ejemplo breve...") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                if (vocabTerm.isNotBlank()) {
                                    onSaveQuickVocab(vocabTerm, vocabMeaning, vocabType, "")
                                    vocabTerm = ""
                                    vocabMeaning = ""
                                    showQuickVocab = false
                                }
                            },
                            enabled = vocabTerm.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0E2A35)
                            )
                        ) {
                            Text("Guardar al banco", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Toolbar ligera de formato Markdown + Editar / Vista previa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FormatChip("H") { appendSnippet("# ") }
                    FormatChip("B") { onNotesChange("$notes**texto**") }
                    FormatChip("I") { onNotesChange("$notes*texto*") }
                    FormatChip("•") { appendSnippet("- ") }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPreviewMode) Color.White else Color.White.copy(alpha = 0.08f))
                        .clickable { isPreviewMode = !isPreviewMode }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isPreviewMode) "Editar" else "Vista previa",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPreviewMode) Color(0xFF0E2A35) else Color.White
                    )
                }
            }

            // Área de edición o vista previa renderizada
            if (isPreviewMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF061219).copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Text(
                        text = renderSimpleMarkdown(notes.ifBlank { "Sin apuntes todavía." }),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            } else {
                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        onNotesChange(it)
                        savedFeedback = false
                        copiedForAi = false
                    },
                    placeholder = { Text("Escribe tus notas, ejemplos o resumen en inglés...") },
                    minLines = 10,
                    maxLines = 18,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                )
            }

            // Footer: Guardar en Temas + Copiar para corregir con IA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable {
                            onSaveNotes()
                            savedFeedback = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (savedFeedback) FeatherIcons.Check else FeatherIcons.Save,
                        contentDescription = null,
                        tint = secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (savedFeedback) "Guardado" else "Guardar nota",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF061219).copy(alpha = 0.60f))
                        .border(1.dp, tertiary.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .clickable {
                            val prompt =
                                "Please correct my English notes/writing about '$activityTitle' and explain my main mistakes:\n\n$notes"
                            clipboard.setText(AnnotatedString(prompt))
                            copiedForAi = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (copiedForAi) FeatherIcons.Check else FeatherIcons.Copy,
                        contentDescription = null,
                        tint = tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (copiedForAi) "Copiado" else "Corregir con IA",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF061219).copy(alpha = 0.60f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

private fun renderSimpleMarkdown(raw: String): AnnotatedString = buildAnnotatedString {
    raw.lines().forEachIndexed { idx, line ->
        if (idx > 0) append("\n")
        when {
            line.startsWith("# ") -> {
                withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)) {
                    append(line.removePrefix("# "))
                }
            }

            line.startsWith("- ") -> {
                append("• ")
                appendInlineStyles(line.removePrefix("- "))
            }

            else -> appendInlineStyles(line)
        }
    }
}

private fun AnnotatedString.Builder.appendInlineStyles(text: String) {
    val parts = text.split("**")
    parts.forEachIndexed { i, part ->
        if (i % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) { append(part) }
        } else {
            val italicParts = part.split("*")
            italicParts.forEachIndexed { j, sub ->
                if (j % 2 == 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(sub) }
                } else {
                    append(sub)
                }
            }
        }
    }
}
