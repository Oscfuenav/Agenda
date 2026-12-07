# Memoria del Proyecto — MiAgenda 2.0 (Jetpack Compose + SQLite)

## 1. Pista elegida y Migración a Jetpack Compose

Se ha completado la **migración gradual a Jetpack Compose con Material Design 3**, manteniendo la **Pista A — Base de Datos Local con SQLite** para la persistencia de datos.

La aplicación consta de **4 pantallas totalmente construidas con Composables**:
- **`MainActivity` / `ContactosScreen`:** Lista de contactos renderizada con `LazyColumn(key = { it.id })`. Incluye un `OutlinedTextField` de búsqueda por nombre, filtro de solo favoritos, contador total, estados de carga/error (`CircularProgressIndicator` / `Text`), botón flotante `FloatingActionButton` y menú de opciones para Ajustes. Cada fila `ContactoItem` responde a clic simple (detalle), doble clic (edición) y pulsación larga (eliminación condicional).
- **`ContactoFormActivity` / `ContactoFormScreen`:** Formulario de creación y edición. Utiliza `OutlinedTextField` para nombre, teléfono, email y notas, un `ExposedDropdownMenuBox` para la categoría (*Amigos, Trabajo, Familia, Otros*) y `Checkbox` para favorito. Los campos usan `rememberSaveable` para no perder lo escrito al girar la pantalla.
- **`ContactoDetalleActivity` / `DetalleContactoScreen`:** Ficha completa del contacto con botones de acción rápida: Llamar (`ACTION_DIAL`), Enviar Correo (`ACTION_SENDTO`, deshabilitado si no hay email), Editar y Eliminar (con `AlertDialog`).
- **`AjustesActivity` / `AjustesScreen`:** Configuración con `SharedPreferences` para el orden por defecto (Nombre o Categoría) y el switch de confirmación de borrado.

---

## 2. Decisiones de diseño en Compose y por qué

- **`LazyColumn` con `key = { it.id }`:** En lugar de `RecyclerView` y `ContactoAdapter`, se utilizó `LazyColumn` asignando la clave estable `it.id` a cada elemento. Esto permite a Compose identificar unívocamente cada fila y optimizar las recomposiciones al añadir, editar o borrar contactos.
- **Estado Elevado (*State Hoisting*):** Todos los composables de pantalla son *stateless* (reciben los datos y las funciones lambda para los eventos), facilitando su reutilización y pruebas de interfaz.
- **`rememberSaveable`:** En el formulario de edición, los campos de texto guardan su estado interno con `rememberSaveable(contacto.id)` para que los datos editados sobrevivan intactos a los eventos de reconfiguración (rotación de pantalla).
- **Mantenimiento de la capa de datos:** La capa de persistencia (`Contacto.kt`, `AgendaRepository.kt`, `SqliteAgendaRepository.kt`, `AgendaDbHelper.kt`, `RepositoryProvider.kt`) se mantuvo **100% intacta**, demostrando la separación entre interfaz y persistencia.

---

## 3. Dificultades y cómo las resolví

- **Doble clic y pulsación larga en Compose:** El modificador estándar `.clickable` no soporta doble clic ni pulsación larga nativamente. Se resolvió utilizando `.combinedClickable(onClick, onDoubleClick, onLongClick)`.
- **Eliminación de código obsoleto:** Se eliminó definitivamente el adaptador `ContactoAdapter.kt` y el layout XML `item_contacto.xml`, reduciendo el acoplamiento y las líneas de código del proyecto.

---

## 4. Qué mejoraría con más tiempo

- **Navegación 100% en Compose (Navigation Compose):** Migrar las transiciones entre las 4 pantallas a una única Actividad principal usando un `NavHost`.
- **Sincronización en la nube (Pista C):** Conectar un backend remoto manteniendo SQLite como caché local sin conexión.
