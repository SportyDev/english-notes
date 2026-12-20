package org.dev.template.feature_plan.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.Copy
import compose.icons.feathericons.X
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.dev.template.core.presentation.components.GlassDialog
import org.dev.template.feature_plan.domain.ActivityType

@Serializable
data class ImportedPlanJson(
    val mes: String = "Plan Mensual",
    val nivel: String = "B1",
    val semanas: List<ImportedWeekJson> = emptyList()
)

@Serializable
data class ImportedWeekJson(
    val semana: Int,
    val dias: Map<String, List<ImportedActivityJson>> = emptyMap()
)

@Serializable
data class ImportedActivityJson(
    val tipo: String,
    val titulo: String,
    val min: Int = 15,
    val contenido: String = "",
    val recurso: String = "",
    val prompt: String = ""
)

data class ImportedActivityDraft(
    val id: Int,
    val weekNumber: Int,
    val dayOfWeek: Int,
    val type: ActivityType,
    val title: String,
    val durationMinutes: Int,
    val content: String,
    val resourceUrl: String,
    val aiPrompt: String
)

private const val MASTER_PROMPT = """
Actúa como un diseñador curricular experto en enseñanza de inglés (enfoque práctico y realista).
Diseña un plan de estudio progresivo de 4 SEMANAS (Lunes a Domingo, con 2 a 3 bloques por día, entre 30 y 45 min diarios en total).

PERSONALIZACIÓN (ajusta antes de enviar):
- Mi nivel actual: B1 (Intermedio)
- Mi objetivo: Fluidez conversacional, comprensión real y vocabulario útil.
- Mes / Título del plan: Plan Mensual

REGLAS ESTRICTAS DE SALIDA:
1. Devuelve ÚNICAMENTE un bloque JSON válido, sin saludos, sin explicaciones ni texto fuera del JSON.
2. Usa exactamente estos tipos en "tipo": GRAMMAR, READING, LISTENING, SHADOWING, WRITING, VOCABULARY, SPEAKING_AI.
3. NO inventes URLs falsas ni links de YouTube inventados. En "recurso" escribe un término de búsqueda exacto (ej. "BBC 6 Minute English remote work") o el nombre del sitio/canal recomendado.
4. Adapta los campos según el tipo de actividad:
   - GRAMMAR: "contenido" = regla clave breve + 3 ejemplos claros. "prompt" = prompt para pedir 5 ejercicios prácticos a una IA.
   - READING: "recurso" = tema/artículo real a buscar (BBC, Aeon, Medium, etc.). "contenido" = objetivo de lectura activa (qué estructuras detectar y qué resumir).
   - LISTENING / SHADOWING: "recurso" = búsqueda exacta para YouTube/podcast. "contenido" = 2 puntos clave a identificar o imitar.
   - WRITING: "contenido" = consigna clara (tema, extensión de 80-120 palabras y 2 estructuras a usar).
   - VOCABULARY: "contenido" = lista de 5 a 7 palabras o phrasal verbs con significado breve en español.
   - SPEAKING_AI: "contenido" = contexto breve del roleplay. "prompt" = prompt completo en inglés listo para pegar en ChatGPT/Gemini (modo voz o chat) con corrección al final.
5. Mantén los textos concisos para que el JSON de las 4 semanas salga completo sin cortarse.

ESTRUCTURA JSON EXACTA:
{
  "mes": "Plan Mensual",
  "nivel": "B1",
  "semanas": [
    {
      "semana": 1,
      "dias": {
        "Lunes": [
          {
            "tipo": "GRAMMAR",
            "titulo": "Present Simple vs Continuous (Stative Verbs)",
            "min": 15,
            "contenido": "Regla: los stative verbs (know, prefer, need, believe) describen estados y no usan -ing.\nEjemplos:\n- I understand the rule now.\n- She prefers quiet mornings.\n- I think it works (opinión) vs I'm thinking about it (proceso).",
            "recurso": "",
            "prompt": "Act as a B1 English tutor. Give me 5 fill-in-the-blank sentences contrasting Present Simple and Continuous with stative verbs. Wait for my answers and explain my mistakes."
          },
          {
            "tipo": "VOCABULARY",
            "titulo": "Daily Routines & Work Phrasal Verbs",
            "min": 15,
            "contenido": "- catch up on: ponerse al día\n- burn out: agotarse\n- wrap up: concluir/cerrar\n- put off: posponer\n- get through: superar/terminar",
            "recurso": "",
            "prompt": ""
          }
        ],
        "Martes": [
          {
            "tipo": "LISTENING",
            "titulo": "Why Quiet Mornings Sharpen Focus",
            "min": 20,
            "contenido": "1. Escucha sin subtítulos 5 min y anota la idea central.\n2. Activa subtítulos en inglés y apunta 3 expresiones naturales.",
            "recurso": "BBC 6 Minute English morning routine focus",
            "prompt": ""
          }
        ],
        "Jueves": [
          {
            "tipo": "SPEAKING_AI",
            "titulo": "Roleplay: Weekly Work Update",
            "min": 15,
            "contenido": "Simula una reunión corta explicando en qué estás trabajando y qué pospusiste esta semana.",
            "recurso": "",
            "prompt": "Act as a friendly B1 English speaking partner. Let's do a 10-minute roleplay where I give you a weekly update on my projects. Ask one question at a time, keep it natural, and gently list my grammar or phrasing mistakes at the end."
          }
        ]
      }
    }
  ]
}
"""

private val DAY_NAME_TO_NUMBER = mapOf(
    "lunes" to 1, "martes" to 2, "miércoles" to 3, "miercoles" to 3,
    "jueves" to 4, "viernes" to 5, "sábado" to 6, "sabado" to 6, "domingo" to 7
)

private val DAY_NUMBER_TO_NAME = mapOf(
    1 to "Lunes", 2 to "Martes", 3 to "Miércoles",
    4 to "Jueves", 5 to "Viernes", 6 to "Sábado", 7 to "Domingo"
)

private val lenientJson = Json { ignoreUnknownKeys = true; isLenient = true }

@Composable
fun ImportPlanDialog(
    isCompact: Boolean,
    onDismiss: () -> Unit,
    onApplyPlan: (monthName: String, level: String, activities: List<ImportedActivityDraft>) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary

    var rawJson by remember { mutableStateOf("") }
    var copiedPrompt by remember { mutableStateOf(false) }
    var parseError by remember { mutableStateOf<String?>(null) }

    var parsedMonthName by remember { mutableStateOf("Plan Mensual") }
    var parsedLevel by remember { mutableStateOf("B1") }
    var drafts by remember { mutableStateOf<List<ImportedActivityDraft>>(emptyList()) }
    var selectedWeek by remember { mutableStateOf(1) }

    fun validateAndParse() {
        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        if (cleaned.isBlank()) {
            parseError = "Pega primero el JSON generado por tu IA."
            return
        }

        runCatching {
            val parsed = lenientJson.decodeFromString<ImportedPlanJson>(cleaned)
            var counter = 0
            val list = buildList {
                parsed.semanas.forEach { w ->
                    val weekNum = w.semana.coerceIn(1, 4)
                    w.dias.forEach { (dayName, items) ->
                        val dayNum = DAY_NAME_TO_NUMBER[dayName.trim().lowercase()] ?: 1
                        items.forEach { act ->
                            add(
                                ImportedActivityDraft(
                                    id = counter++,
                                    weekNumber = weekNum,
                                    dayOfWeek = dayNum,
                                    type = parseActivityType(act.tipo),
                                    title = act.titulo.trim(),
                                    durationMinutes = act.min.coerceIn(5, 180),
                                    content = act.contenido.trim(),
                                    resourceUrl = act.recurso.trim(),
                                    aiPrompt = act.prompt.trim()
                                )
                            )
                        }
                    }
                }
            }
            if (list.isEmpty()) error("El JSON no contiene actividades.")
            parsedMonthName = parsed.mes.ifBlank { "Plan Mensual" }
            parsedLevel = parsed.nivel.ifBlank { "B1" }
            drafts = list
            selectedWeek = list.first().weekNumber
            parseError = null
        }.onFailure { e ->
            val detail = e.message?.take(80) ?: "revisa el formato"
            parseError = "JSON inválido: $detail"
        }
    }

    GlassDialog(
        onDismissRequest = onDismiss,
        maxWidth = if (isCompact) 480.dp else 940.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF091922).copy(alpha = 0.92f))
                .verticalScroll(rememberScrollState())
                .padding(if (isCompact) 18.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Importar Plan IA",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Genera tu plan mensual con tu IA favorita y pégalo aquí",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FeatherIcons.X,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Contenido: 2 columnas en Desktop / apilado en Móvil
            val inputColumn: @Composable (Modifier) -> Unit = { mod ->
                Column(mod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Paso 1: Copiar Prompt Maestro
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF061219).copy(alpha = 0.72f))
                            .border(1.dp, tertiary.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Paso 1 · Obtén el JSON",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Copia el prompt y pégalo en ChatGPT, Gemini o Claude.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF091922).copy(alpha = 0.85f))
                                .border(1.dp, tertiary.copy(alpha = 0.75f), RoundedCornerShape(50))
                                .clickable {
                                    clipboard.setText(AnnotatedString(MASTER_PROMPT.trim()))
                                    copiedPrompt = true
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (copiedPrompt) FeatherIcons.Check else FeatherIcons.Copy,
                                contentDescription = null,
                                tint = tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (copiedPrompt) "Prompt copiado" else "Copiar Prompt Maestro",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    // Paso 2: Textarea JSON
                    Text(
                        text = "Paso 2 · Pega aquí el JSON de las 4 semanas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = rawJson,
                        onValueChange = {
                            rawJson = it
                            parseError = null
                        },
                        placeholder = {
                            Text(
                                text = "{ \"mes\": \"Enero\", \"semanas\": [ ... ] }",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        ),
                        minLines = if (isCompact) 6 else 10,
                        maxLines = if (isCompact) 8 else 12,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (parseError != null) {
                        Text(
                            text = parseError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFB4AB)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, secondary.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .clickable { validateAndParse() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Validar y previsualizar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            val previewColumn: @Composable (Modifier) -> Unit = { mod ->
                val weekDrafts = drafts.filter { it.weekNumber == selectedWeek }
                val weekMinutes = weekDrafts.sumOf { it.durationMinutes }

                Column(
                    modifier = mod
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF061219).copy(alpha = 0.65f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pestañas Sem 1..4 + minutos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            (1..4).forEach { w ->
                                val active = w == selectedWeek
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) Color.White else Color.Transparent)
                                        .clickable { selectedWeek = w }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Sem $w",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) Color(0xFF0E2A35) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = "$weekMinutes min",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = secondary
                        )
                    }

                    if (drafts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aquí verás la vista previa editable de tus 4 semanas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (weekDrafts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Sin actividades en Semana $selectedWeek.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val grouped = weekDrafts.groupBy { it.dayOfWeek }.toSortedMap()
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            grouped.forEach { (dayNum, items) ->
                                Text(
                                    text = DAY_NUMBER_TO_NAME[dayNum] ?: "Día $dayNum",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                items.forEach { item ->
                                    val isSpeaking = item.type == ActivityType.SPEAKING_AI
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF091922).copy(alpha = 0.72f))
                                            .border(
                                                1.dp,
                                                if (isSpeaking) tertiary.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${item.type.label} · ${item.durationMinutes} min",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSpeaking) tertiary else secondary
                                            )
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White
                                            )
                                        }
                                        Icon(
                                            imageVector = FeatherIcons.X,
                                            contentDescription = "Quitar",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { drafts = drafts.filterNot { it.id == item.id } }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isCompact) {
                inputColumn(Modifier.fillMaxWidth())
                previewColumn(Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    inputColumn(Modifier.weight(0.45f))
                    previewColumn(Modifier.weight(0.55f))
                }
            }

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onApplyPlan(parsedMonthName, parsedLevel, drafts) },
                    enabled = drafts.isNotEmpty(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0E2A35)
                    )
                ) {
                    Text(
                        text = "Aplicar Plan al Mes",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

private fun parseActivityType(raw: String): ActivityType {
    return when (raw.trim().lowercase()) {
        "grammar", "gramática", "gramatica" -> ActivityType.GRAMMAR
        "reading" -> ActivityType.READING
        "listening" -> ActivityType.LISTENING
        "shadowing" -> ActivityType.SHADOWING
        "writing" -> ActivityType.WRITING
        "vocabulary", "vocabulario" -> ActivityType.VOCABULARY
        "speaking_ai", "speaking con ia", "speaking" -> ActivityType.SPEAKING_AI
        else -> ActivityType.fromCode(raw)
    }
}
