# english-tracker

Aplicación local para organizar mi estudio diario de inglés sin depender de Notion ni de APIs de IA integradas. Todo vive en una base de datos SQLite en mi equipo.

## Por qué existe esto
Quería dejar de perder tiempo armando dashboards o pagando/configurando llaves de API solo para practicar. La idea es simple: abrir la app, ver qué toca hoy, hacer mis notas, registrar los errores que cometo al hablar y copiar el prompt de la clase para practicar *speaking* en cualquier IA externa.

## Qué hace ahora mismo
* **Plan mensual editable:** Rutinas organizadas por bloques de 4 semanas que avanzan en orden. Puedo cambiar tiempos, mover actividades (*reading, listening, shadowing, gramática, writing, speaking*) o importar un plan nuevo pegando un JSON/Markdown.
* **Habit tracker:** Cuadrícula de actividad con vista por días, semanas y meses.
* **Temas y apuntes:** Notas rápidas y lista de ejemplos propios agrupados por nivel (A1–C2).
* **Vocabulario y errores:** Captura rápida de expresiones nuevas y registro `❌ -> ✅` vinculado al tema que esté repasando.
* **Prompts por sesión:** Cada clase o bloque de *speaking* guarda su propio prompt editable listo para copiar al portapapeles.

## Estado
En desarrollo. Ahorita el enfoque está en dejar listas las interfaces (escritorio y móvil) y el esquema local de SQLite.

## Licencia
Distribuido bajo la licencia **PolyForm Noncommercial 1.0.0**. El código es público para referencia y uso personal, pero no se permite su uso comercial. Revisa el archivo `LICENSE` para más detalles.
