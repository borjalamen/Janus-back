# JanusHub — Guía Completa de Usuario

> **Propósito de este documento:** Descripción exhaustiva de todas las funcionalidades de la plataforma JanusHub, orientada a alimentar una IA consultora que pueda responder preguntas sobre el sistema con precisión y detalle.

---

## 1. ¿Qué es JanusHub?

JanusHub es una plataforma interna de gestión DevOps desarrollada para el equipo de DevOps/Minsait. Centraliza en una sola aplicación web todo lo necesario para:

- Gestionar proyectos y su información técnica
- Organizar el trabajo mediante tableros Scrum
- Registrar y resolver errores en una bitácora
- Planificar tareas y jornadas en un calendario semanal
- Documentar procedimientos técnicos paso a paso
- Almacenar y consultar documentos por proyecto
- Gestionar formación y rutas de aprendizaje
- Monitorizar el estado de la infraestructura
- Registrar herramientas del equipo
- Solicitar tareas DevOps a los miembros del equipo
- Ofrecer un asistente de IA integrado (estilo Clippy)
- Mostrar vídeos multimedia y descargables

**Stack tecnológico:**
- **Frontend:** Angular 20, Angular Material, ngx-translate (i18n), standalone components
- **Backend:** Spring Boot 3.5.0, Java 21, MongoDB Atlas (base de datos en la nube)
- **Autenticación:** JWT (tokens en localStorage)
- **Email:** Brevo/SendGrid (SMTP)
- **IA:** modelo de lenguaje integrado en backend
- **WebSocket:** Notificaciones en tiempo real

---

## 2. Roles y permisos

JanusHub tiene **4 niveles de acceso**. Cada usuario tiene asignado un rol que determina qué opciones del menú ve y qué acciones puede realizar:

| Rol | Descripción | Acceso |
|---|---|---|
| `invitado` | Sin sesión iniciada / no autenticado | Solo puede ver la página de bienvenida y el formulario "Únete al equipo" |
| `consultor` | Acceso de solo lectura | Puede consultar proyectos, procedimientos, documentos, formación y multimedia, pero **no puede crear, editar ni eliminar** |
| `devops` | Miembro del equipo | Acceso completo a la mayoría de módulos: puede crear y editar registros, gestionar el Scrum board, planificación, bitácora, etc. |
| `admin` | Administrador | Acceso total, incluyendo el panel de administración: gestión de usuarios, parámetros de la app, base de datos, solicitudes de unión |

---

## 3. Estructura de la aplicación

La app tiene un **menú lateral** (sidenav) que se organiza en grupos colapsables:

### 3.1 Menú lateral — Grupos y rutas

| Grupo | Ítem | Ruta | Icono | Requiere rol |
|---|---|---|---|---|
| **Inicio** | Bienvenida | `/home` | home | No |
| **Inicio** | Dashboard | `/dashboard` | dashboard | No |
| **Gestión de proyectos** | Proyectos | `/projects` | folder_open | Sí |
| **Gestión de proyectos** | Scrum | `/scrum` | view_week | Sí |
| **Gestión de proyectos** | Estimación | `/estimacion` | timeline | Sí |
| **Gestión de proyectos** | Planificación | `/planificacion` | event_note | Sí |
| **Operación y procesos** | Procedimientos | `/procedimientos` | assignment | Sí |
| **Operación y procesos** | Bitácora | `/bitacora` | bug_report | Sí |
| **Infraestructura** | Infraestructura | `/infraestructura` | storage | Sí |
| **Infraestructura** | Herramientas | `/herramientas` | build | Sí |
| **Conocimiento** | Documentos | `/documents` | upload_file | Sí |
| **Conocimiento** | Formación | `/formacion` | school | Sí |
| **Recursos** | Multimedia | `/multimedia` | perm_media | Sí |
| **Recursos** | Descargables | `/descargables` | download | No |
| **Administración** | Administración | `/administracion` | admin_panel_settings | Sí (admin) |
| **Contacto** | Petición | `/peticion` | send | Sí |
| **Contacto** | Únete | `/unete` | person_add | Sí |

El menú lateral muestra u oculta ítems dinámicamente según el rol del usuario. Los grupos se abren/cierran con un botón "+".

### 3.2 Barra superior

En la parte superior del contenido se muestran:
- **Logos de acceso rápido** a herramientas externas: Git Intranet Gencat, Codi Qualitat Solucions Gencat, Jenkins Binaris SIC, SonarQube, Jenkins Minsait, Nexus, Kibana, Gencat iCat.
- **Idioma:** selector de idioma (es/ca/en).
- **Usuario:** botón con el nombre del usuario logado que abre un menú con: avatar, ir al perfil, cambiar idioma, cerrar sesión.
- **Avatar:** imagen circular del usuario si tiene avatar cargado, o icono genérico.
- **Notificaciones:** icono de campana con badge numérico que muestra notificaciones push en tiempo real (WebSocket).
- **Citas motivacionales:** en la parte inferior aparece una cita rotatoria aleatoria cada 6 segundos con transición suave.

### 3.3 Asistente IA (Clippy)

En el margen inferior-derecho hay un botón persistente estilo "Clippy" que abre un panel de chat. Permite hacer preguntas en lenguaje natural y recibe respuestas generadas por el modelo de IA del backend: **Groq** (`llama-3.1-8b-instant`) por defecto o el modelo local **Qwen2.5-7B**, según la configuración del entorno. Soporta historial de mensajes en la sesión y lectura en voz alta de la última respuesta (TTS del navegador). Mientras la IA responde, el botón **Enviar** se convierte en **Cancelar** para detener la petición. Cada mensaje muestra su fecha y hora, y cada respuesta indica el tiempo que tardó.

---

## 4. Login / Autenticación

Al acceder a la app sin sesión iniciada, el usuario ve un rol `invitado` con menú muy reducido. Para acceder al resto de funcionalidades, debe hacer clic en el botón de login (icono de usuario en la barra superior), lo que abre un diálogo modal con:

- **Campo usuario** (username)
- **Campo contraseña**
- Botón "Iniciar sesión"

Tras autenticarse, el sistema:
1. Guarda el JWT en localStorage.
2. Lee el rol y nombre del token.
3. Actualiza el menú lateral para mostrar los ítems correspondientes al rol.
4. Carga el avatar del usuario si tiene uno configurado.

---

## 5. Página de bienvenida (`/home`)

Página informativa sobre el equipo DevOps. Contiene:

- **Título y descripción** del equipo.
- **¿Quiénes somos?** Descripción del equipo.
- **¿Qué hacemos?** Lista de servicios ofrecidos, agrupados en:
  - Cultura DevOps: implantación, asesoramiento.
  - CI/CD: pipelines, automatización, SonarQube.
  - Entornos: cloud, on-prem.
  - Bases de datos: SQL, NoSQL.
  - Gobernanza: plantillas, formación.
- **Misión:** entregar software más rápido, con calidad, estandarizado y agnóstico de tecnología.
- **Contacto:** lista de miembros del equipo con email directo (Raúl, Rubén, Fernando, Borja).

---

## 6. Dashboard (`/dashboard`)

Panel de control con KPIs (indicadores clave) del estado actual del equipo. **Solo usuarios con privilegios** (devops/admin) ven todos los datos.

### 6.1 Tarjetas KPI (fila superior)

| Tarjeta | Qué muestra | Navega a |
|---|---|---|
| Peticiones | Total de peticiones de tareas + cuántas están PENDIENTES | `/peticion` |
| Proyectos | Total de proyectos registrados | `/proyectos` |
| Bitácora | Total de entradas en la bitácora de errores (solo privilegiados) | `/bitacora` |
| Solicitudes unión pendientes | Cuántas personas han solicitado unirse al equipo (solo privilegiados) | `/administracion` |
| Usuarios | Total de usuarios registrados (solo admin) | `/administracion` |
| Backlog | Total de tareas en backlog Scrum (solo privilegiados) | `/scrum` |

### 6.2 Sprint activo

Si hay un sprint activo, muestra:
- Identificador del sprint (ej: `SPRINT-20260424-AB12`)
- Fecha de inicio (y fin si aplica)
- **Barra de progreso de tareas** con porcentaje completado
- Desglose: cuántas tareas en TODO / DOING / DONE
- **Barra de progreso de horas** (horas completadas / horas totales)
- Enlace para ir al tablón Scrum

Si no hay sprint activo, muestra un mensaje con un enlace para iniciar uno.

### 6.3 Columnas: Peticiones recientes y Bitácora reciente

Dos columnas muestran las últimas peticiones de tarea y últimas entradas de bitácora, con enlace directo a cada módulo.

---

## 7. Proyectos (`/projects`)

Módulo para gestionar la información técnica de todos los proyectos del cliente.

### 7.1 Listado de proyectos

- Tarjetas con: código de proyecto, nombre, lote, departamento.
- Búsqueda en tiempo real por cualquier campo.
- Paginación si hay más de N proyectos.
- Acciones por tarjeta: **Ver** 👁️, **Editar** ✏️ (solo si puede gestionar proyectos), **Eliminar** 🗑️.

### 7.2 Crear/Editar proyecto

Formulario con los campos:
- Código de proyecto, nombre, código de imputación, lote, departamento.
- URLs de entorno: Desarrollo, Integración, Preproducción, Producción.
- Responsable de proyecto, responsable técnico, hora del Daily.
- IPs asociadas.
- Herramientas del proyecto.
- Nodos Jenkins del proyecto.
- Imágenes Docker.
- Pipelines.
- Repositorios.
- Bases de datos (BBDD).
- OpenShift.
- Usuarios del proyecto.
- Equipo Minsait (miembros).
- Máquinas de desarrollo.
- Herramientas MIND.
- Documentos adjuntos.
- Notas generales y notas de entorno.

### 7.3 Vista detalle de proyecto

Al ver un proyecto, se muestra toda la información en un panel detallado de solo lectura con toda la ficha técnica organizada por secciones.

### 7.4 Importar proyectos

Los usuarios con permisos pueden importar proyectos desde un archivo externo.

---

## 8. Scrum Board (`/scrum`)

Tablón Kanban para gestionar el trabajo del equipo mediante sprints y tareas.

### 8.1 Sprints

- **Sin sprint activo:** se muestra un CTA para iniciar un nuevo sprint (`Iniciar Sprint`).
- **Con sprint activo:** aparece un banner con el identificador del sprint, fecha de inicio, y botón para **Finalizar Sprint**.
- Al finalizar un sprint, las tareas completadas quedan archivadas.

### 8.2 Crear tareas

Formulario en la parte superior del tablón:
- **Título** (obligatorio): nombre de la tarea.
- **Estimación** (horas): tiempo estimado.
- **Prioridad** (0-150): número de prioridad (menor = más urgente).
- **Asignado a:** selector con los miembros del equipo.
- **Descripción:** campo de texto libre.
- Las tareas se guardan como borrador automáticamente en localStorage mientras se rellena el formulario.

### 8.3 Tablón Kanban (Tab "Tablón")

Tres columnas:
- **TODO:** tareas pendientes de empezar.
- **DOING:** tareas en progreso.
- **DONE:** tareas completadas.

Cada tarjeta muestra: título, ID interno, estimación, prioridad (con etiqueta de nivel: alta/media/baja), asignado, descripción. Las tarjetas se pueden:
- **Mover** entre columnas con botones de flecha.
- **Editar** en línea (clic en el icono de edición).
- **Eliminar** con el botón de papelera.
- **Comentar**: añadir comentarios con autor y timestamp.

### 8.4 Import / Export

- **Importar CSV:** cargar tareas desde un fichero CSV con la plantilla del sistema.
- **Importar PDF:** extrae tareas desde un PDF usando IA.
- **Exportar CSV:** descargar todas las tareas actuales en formato CSV.
- **Exportar PDF:** generar un PDF con el estado actual del sprint.
- **Descargar plantilla CSV:** obtener la plantilla vacía para importación.

### 8.5 Búsqueda

Barra de búsqueda que filtra las tarjetas del tablón en tiempo real por título, descripción o asignado.

---

## 9. Estimación (`/estimacion`)

Herramienta para crear estimaciones de esfuerzo para proyectos o peticiones.

### 9.1 Metadatos de la estimación

- Nombre de la estimación.
- Código de proyecto y nombre del proyecto.
- Solicitante (nombre y email).
- Notas generales.

### 9.2 Tabla de estimación

- Se añaden **tareas** (filas) y **semanas** (columnas).
- Cada celda permite introducir horas estimadas para esa tarea en esa semana.
- Total automático por tarea y por semana.
- Las estimaciones se guardan automáticamente con botón "Guardar".

### 9.3 Comentarios

Panel lateral de comentarios sobre la estimación, con historial de conversación entre miembros.

### 9.4 Export / Import

- **Exportar CSV** con la tabla completa.
- **Exportar PDF** con formato profesional.
- **Enviar por email** directamente al solicitante.
- **Importar CSV** para cargar datos previamente exportados.

### 9.5 Historial de estimaciones (Tab "Historial")

Lista de todas las estimaciones guardadas. Se pueden abrir, editar o eliminar.

---

## 10. Planificación (`/planificacion`)

Calendario semanal para registrar la dedicación diaria por proyecto.

### 10.1 Vista

- Rejilla con **días de la semana** (columnas) y **eventos** (bloques).
- Navegación entre semanas con botones ◀ ▶.
- Los fines de semana aparecen sombreados.

### 10.2 Eventos

Cada evento representa un bloque de trabajo con:
- **Proyecto** al que se imputa.
- **Hora de inicio y fin**.
- **URL de Jira** (enlace opcional).
- **Tipo de DevOps** (actividad concreta).
- **Responsable** del evento.
- **Tipo de evento:** DEV, INT, PRE, PRO, TRAIN (formación), OTHER (otro), ABSENCE (ausencia/vacaciones).

Los eventos se codifican por color según su tipo (DEV=azul, PRE=amarillo, PRO=rojo, TRAIN=verde, etc.).

### 10.3 Crear/Editar eventos

Clic en cualquier día (o en el botón "+ Añadir evento") abre un diálogo modal con el formulario de creación. Para editar, clic sobre un evento existente. Para eliminar, botón ✖ en la esquina del evento.

### 10.4 Leyenda

En la parte inferior hay una leyenda visual con los colores de cada tipo de evento.

---

## 11. Procedimientos (`/procedimientos`)

Módulo para documentar procedimientos técnicos paso a paso.

### 11.1 Crear/Editar procedimiento

Formulario con:
- **Título** del procedimiento.
- **Descripción** general.
- **Tags** (etiquetas separadas por comas, solo letras, números y guiones).
- **Responsable principal** del procedimiento.
- **Steps (pasos):** lista ordenada de pasos, cada uno con:
  - Número de paso (automático).
  - Título del paso.
  - Responsable del paso.
  - Tags del paso.
  - Imagen (URL directa u archivo subido).
  - Descripción del paso.
  - Archivos adjuntos (imágenes, PDF, Word, Excel, TXT).

### 11.2 Listado de procedimientos

Lista todos los procedimientos con: título, descripción, tags, responsable. Acciones: exportar a PDF, editar ✏️, eliminar 🗑️. Al pulsar una fila se abre su vista detalle.

### 11.3 Vista detalle

Al abrir un procedimiento, se muestra como una guía estructurada con todos sus pasos. Los pasos tienen imágenes visualizables, archivos descargables y se pueden ver en pantalla completa. Desde la cabecera de la vista detalle también se exporta a PDF.

El PDF incluye los datos del procedimiento y todos sus pasos con sus imágenes, con el logo de JanusHub en cada página y el número de página al pie.

### 11.4 Búsqueda

Barra de búsqueda que filtra por título, descripción o tags.

---

## 12. Bitácora de errores (`/bitacora`)

Registro de errores encontrados en los proyectos, con sus soluciones documentadas.

### 12.1 Crear entrada de bitácora

Formulario con:
- **Contexto:** en qué situación se encontró el error.
- **Descripción del error:** texto libre.
- **Entorno:** se pueden marcar uno o varios entornos donde ocurre:
  - Minsait (azul)
  - Preproducción (amarillo)
  - Producción (rojo)
  - El indicador visual muestra un degradado de los entornos seleccionados.
- **Soluciones:** lista de soluciones numeradas, cada una con:
  - Número de paso (automático).
  - Entorno al que aplica (Minsait / Pre / Pro).
  - Descripción de la solución.
  - Archivo adjunto (imagen, PDF, Word, Excel, TXT, CSV).

### 12.2 Listado de entradas

Lista todos los registros de errores con: contexto, entorno (con indicador de color), fecha, tags. Acciones: ver 👁️, editar ✏️, eliminar 🗑️.

### 12.3 Vista detalle

Muestra el error completo con todas sus soluciones documentadas, incluyendo archivos adjuntos. Los archivos se pueden previsualizar directamente si son imágenes.

### 12.4 Búsqueda y filtros

Búsqueda por contexto, descripción del error o tags.

---

## 13. Infraestructura (`/infraestructura`)

Monitor visual del estado de los entornos de los proyectos.

### 13.1 Tarjetas de proyecto

Cada proyecto aparece como una tarjeta con:
- **Nombre** del proyecto y código.
- **Semáforo visual** (SVG animado con 3 círculos: rojo, amarillo, verde) que indica el estado:
  - **UP** (verde): entorno accesible.
  - **WARN** (amarillo): degradado o con problemas parciales.
  - **DOWN** (rojo): entorno caído o no accesible.
- **Etiqueta de estado** en texto.
- **Botón "Comprobar"**: lanza una comprobación en tiempo real del estado del entorno (hace ping/health-check al backend).

### 13.2 Filtro

Barra de búsqueda que filtra las tarjetas por nombre de proyecto.

---

## 14. Herramientas (`/herramientas`)

Catálogo de herramientas del equipo (herramientas de trabajo, librerías, utilidades, etc.).

### 14.1 Listado

Lista todas las herramientas con: nombre, descripción resumida, tags. Al seleccionar una, aparece el detalle en el panel derecho.

### 14.2 Detalle de herramienta

Muestra:
- **Nombre** y descripción completa.
- **Funcionalidad:** para qué se usa.
- **Pasos de instalación** (bloque de texto con formato `pre`).
- **Proyectos** donde se utiliza.

### 14.3 Crear/Editar herramienta

Modal con formulario:
- Nombre.
- Descripción.
- Funcionalidad.
- Tags (separados por comas).
- Pasos de instalación.
- Proyectos donde aplica (separados por comas).

Acciones: crear ✔, editar ✏️, ver (solo lectura) 👁️, eliminar 🗑️.

### 14.4 Búsqueda

Filtra en tiempo real por nombre, descripción o tags.

---

## 15. Documentos (`/documents`)

Gestión de documentos técnicos organizados por proyecto.

### 15.1 Estructura

Los documentos se organizan en carpetas por proyecto. Cada proyecto aparece con:
- Icono de carpeta.
- Nombre del proyecto.
- Lista de documentos asociados.

### 15.2 Acciones sobre documentos

Por cada documento: **Ver** 👁️ (previsualización inline), **Descargar** 📥, **Eliminar** 🗑️ (solo gestores).

### 15.3 Añadir documento

Solo usuarios con permisos de gestión pueden añadir documentos. El popup de alta permite:
- Seleccionar el proyecto destino.
- Subir el archivo (hasta 100 MB).

### 15.4 Paginación y búsqueda

Si hay muchos proyectos, se pagina. La barra de búsqueda filtra por nombre de proyecto.

---

## 16. Formación (`/formacion`)

Módulo para gestionar recursos de aprendizaje del equipo.

### 16.1 Pestaña "Todos"

Lista plana de todos los recursos formativos disponibles: cursos, tutoriales, documentos, etc. Cada ítem tiene: nombre, descripción, link, tags, ubicación.

### 16.2 Pestaña "Rutas de formación"

Vista de dos columnas:
- **Panel izquierdo:** lista de rutas de formación (Learning Paths) con nombre y audiencia objetivo.
- **Panel derecho:** al seleccionar una ruta, muestra su detalle:
  - Nombre y audiencia.
  - Objetivos.
  - Prerrequisitos.
  - Lista de ítems formativos con orden, título, duración, link, descripción.

### 16.3 Crear/Editar rutas

Los usuarios con rol devops o admin pueden:
- Crear una nueva ruta con nombre, audiencia, objetivos y prerrequisitos.
- Añadir ítems formativos a la ruta.
- Editar o eliminar rutas existentes.
- **Importar desde Excel** con la plantilla del sistema.
- **Descargar plantilla Excel** para rellenar offline.
- **Exportar ruta a CSV**.

### 16.4 Búsqueda

Filtra tanto en el listado de rutas como en el listado de todos los recursos.

---

## 17. Multimedia (`/multimedia`)

Biblioteca de vídeos técnicos del equipo.

### 17.1 Búsqueda y listado

- Barra de búsqueda por título o descripción.
- Resultados en forma de tarjetas con: miniatura del vídeo (o fallback ▶), título, descripción, duración.

### 17.2 Reproductor

Al hacer clic en una tarjeta (en la miniatura o en el título) se abre un modal con:
- **Reproductor de vídeo** HTML5 con autoplay.
- Título del vídeo.
- Botón de descarga 📥.
- Botón de cierre.

### 17.3 Descarga directa

Botón de descarga por tarjeta sin necesidad de abrir el reproductor.

---

## 18. Descargables (`/descargables`)

Sección pública (accesible sin login) con archivos descargables del equipo.

### 18.1 Listado

Cada archivo muestra: nombre, peso del archivo, descripción, fecha de última modificación.

### 18.2 Descargar

Botón de descarga directo. Mientras se descarga, el botón cambia a "Descargando..." y se deshabilita para evitar duplicados.

### 18.3 Búsqueda

Filtra los archivos por nombre o descripción.

---

## 19. Panel de Administración (`/administracion`)

Solo accesible para usuarios con rol **admin**. Contiene 6 pestañas:

### 19.1 Pestaña: Usuarios

- **Listado completo de usuarios** con: nombre, rol(es), email.
- **Buscar** usuarios.
- **Crear usuario** nuevo (popup modal con: usuario, contraseña, nombre completo, email, teléfono, rol).
- **Editar** usuario existente (mismos campos).
- **Deshabilitar** usuario (borrado lógico, no físico).
- **Descargar CV** del usuario en PDF (si tiene CV subido).
- Paginación si hay muchos usuarios.

### 19.2 Pestaña: App

Gestión de configuración de la aplicación (versión, parámetros generales, etc.).

### 19.3 Pestaña: Parámetros (Param)

Gestión de parámetros configurables de la app (ej: lista de asignados para el Scrum, opciones de DevOps para peticiones, etc.).

### 19.4 Pestaña: Base de datos (DB)

Herramientas de administración de la base de datos MongoDB: backup, restore, limpieza de registros, etc.

### 19.5 Pestaña: Solicitudes de acceso (Requests)

Lista de solicitudes de personas que han pedido unirse al equipo a través del formulario `/unete`. Muestra nombre, email, comentarios y fecha. El admin puede aprobar o rechazar cada solicitud. El badge numérico en la pestaña indica cuántas solicitudes hay pendientes.

### 19.6 Pestaña: Peticiones de tareas

Lista de todas las peticiones de tarea enviadas a través de `/peticion`. Muestra: solicitante, proyecto, código, tarea Jira, DevOps asignado, descripción, prioridad, estado (PENDIENTE / EN PROCESO / COMPLETADA). El admin puede cambiar el estado de cada petición. El badge numérico indica cuántas peticiones hay pendientes.

---

## 20. Petición de tarea (`/peticion`)

Formulario para que cualquier usuario o cliente del equipo solicite una tarea DevOps.

### 20.1 Campos del formulario

- **Nombre del solicitante** (obligatorio).
- **Email del solicitante** (obligatorio, validación de formato).
- **Nombre del proyecto** (obligatorio).
- **Código del proyecto** (obligatorio).
- **Tarea Jira** (ticket de referencia, obligatorio).
- **DevOps asignado** (selector con los miembros del equipo, obligatorio).
- **Descripción** de la tarea (texto libre).
- **Prioridad** (Alta / Media / Baja).

### 20.2 Envío

Al enviar, el sistema:
1. Guarda la petición en la base de datos con estado `PENDIENTE`.
2. Envía un **email de notificación** al DevOps asignado con los detalles de la petición.
3. Muestra confirmación al usuario.

### 20.3 Historial de peticiones propias

El usuario puede ver sus peticiones anteriores y el estado actual de cada una.

---

## 21. Únete al equipo (`/unete`)

Formulario público para que personas externas soliciten unirse al equipo DevOps.

### 21.1 Campos del formulario

- **Nombre completo** (obligatorio).
- **Email** (obligatorio, validación de formato).
- **Comentarios** (texto libre, opcional).

### 21.2 Envío

Al enviar:
1. Se guarda la solicitud en la base de datos.
2. Se envía un email al equipo con los datos del solicitante.
3. Los administradores ven la solicitud en el panel de Administración (pestaña "Solicitudes").

---

## 22. Perfil de usuario (`/usuari/:id`)

Página accesible desde el menú de usuario (clic en el nombre en la barra superior) o desde el panel de administración.

### 22.1 Información mostrada

- **Avatar** del usuario (imagen circular, o icono genérico si no tiene).
- **Nombre completo**.
- **Cargo/posición**.
- **Roles** (badges de color).
- **Estado** (Activo/Inactivo con icono).
- **Botón "Descargar CV"** si el usuario tiene CV subido.

### 22.2 Secciones del perfil (estilo CV)

- **Información de Contacto:** email, teléfono, ubicación, nombre de usuario.
- **Información Profesional:** departamento, lote, fecha de incorporación.
- **Habilidades técnicas y lenguajes de programación.**
- **Proyectos actuales.**
- **Notas adicionales.**

### 22.3 Editar perfil

Desde la propia ficha se pueden editar los campos del perfil (nombre, teléfono, ubicación, etc.) y **subir/cambiar el avatar** (imagen de perfil, archivos de imagen hasta 100 MB).

---

## 23. Sistema de notificaciones

JanusHub tiene un sistema de **notificaciones en tiempo real** basado en WebSocket.

### 23.1 Campana de notificaciones

Icono de campana en la barra superior con badge numérico que indica cuántas notificaciones no leídas hay.

### 23.2 Panel de notificaciones

Al hacer clic en la campana se abre un panel lateral con el listado de notificaciones recientes. Cada notificación tiene: icono, título, descripción, timestamp.

### 23.3 Tipos de notificaciones

- Nueva petición de tarea recibida.
- Cambio de estado en una petición.
- Nueva solicitud de unión al equipo.

### 23.4 Gestión

Botón para marcar todas las notificaciones como leídas. Las notificaciones leídas desaparecen del contador del badge.

---

## 24. Búsqueda global

Casi todas las páginas tienen una **barra de búsqueda** en la parte superior que filtra en tiempo real el contenido de esa sección específica. La búsqueda es:
- **Instantánea:** sin necesidad de pulsar Enter.
- **Insensible a mayúsculas/minúsculas.**
- **Limpiable** con el botón ✗.

---

## 25. Citas motivacionales

En la barra inferior de la aplicación aparece una cita motivacional que rota de forma aleatoria cada 6 segundos. Las citas:
- Se cargan desde el archivo `assets/quotes.json` (más de 500 entradas).
- Se mezclan aleatoriamente al cargar la app.
- Cada cambio elige un índice aleatorio distinto al anterior (nunca repite consecutivamente).
- Tienen una transición suave de aparición/desaparición (900ms).
- Incluyen más de 50 autores distintos: desde líderes tecnológicos (Steve Jobs, Elon Musk), hasta filósofos clásicos (Aristóteles, Séneca), pasando por humor de oficina y citas del equipo ("Fer").

---

## 26. Internacionalización (i18n)

La aplicación está completamente traducida con ngx-translate. Los idiomas disponibles son:
- **Español** (es) — idioma por defecto.
- **Catalán** (ca).
- **Inglés** (en).

El idioma seleccionado se guarda en localStorage y persiste entre sesiones. El selector de idioma está en el menú de usuario (barra superior).

---

## 27. Spinner de carga

Un spinner global se muestra automáticamente sobre toda la pantalla durante las peticiones HTTP. Se implementa mediante un interceptor Angular que intercepta todas las llamadas al API y activa/desactiva el spinner.

---

## 28. Backend — API REST

El backend expone los siguientes endpoints principales en `/api/`:

| Endpoint | Descripción |
|---|---|
| `POST /api/auth/login` | Autenticación, devuelve JWT |
| `GET/POST/PUT/DELETE /api/projects` | CRUD proyectos |
| `GET/POST/PUT/DELETE /api/scrum/tasks` | CRUD tareas Scrum |
| `GET/POST/PUT/DELETE /api/scrum/sprints` | CRUD sprints |
| `GET/POST/PUT/DELETE /api/estimaciones` | CRUD estimaciones |
| `GET/POST/PUT/DELETE /api/planificacion` | CRUD eventos planificación |
| `GET/POST/PUT/DELETE /api/procedimientos` | CRUD procedimientos |
| `GET/POST/PUT/DELETE /api/bitacora` | CRUD bitácora |
| `GET/POST/PUT/DELETE /api/formacion` | CRUD formación |
| `GET/POST/PUT/DELETE /api/herramientas` | CRUD herramientas |
| `GET /api/infraestructura` | Estado de infraestructura |
| `GET/POST/PUT/DELETE /api/documents` | CRUD documentos |
| `GET/POST/DELETE /api/multimedia` | CRUD vídeos multimedia |
| `GET /api/descargables` | Listado de archivos descargables |
| `GET/POST/PUT/DELETE /api/users` | CRUD usuarios (admin) |
| `GET/POST/PUT /api/peticion` | CRUD peticiones de tarea |
| `GET/POST /api/unete` | CRUD solicitudes de unión |
| `GET /api/dashboard/kpis` | KPIs para el dashboard |
| `POST /api/ai/query` | Consulta al asistente IA |
| `POST /api/ai/cancel` | Cancela una consulta al asistente IA en curso (`requestId` de la consulta) |
| `GET /api/profile` | Perfil del usuario autenticado |
| `POST /api/profile/avatar` | Subir avatar de usuario |
| `POST /api/profile/cv` | Subir CV de usuario |
| `WS /ws/notifications` | WebSocket de notificaciones push |

---

## 29. Base de datos — Colecciones MongoDB

| Colección | Modelo | Descripción |
|---|---|---|
| `users` | Users | Usuarios de la plataforma con roles, avatar, CV |
| `projects` | Project | Proyectos con toda su información técnica |
| `scrum_tasks` | ScrumTask | Tareas del tablón Scrum con comentarios |
| `scrum_sprints` | ScrumSprint | Sprints con snapshots de progreso |
| `estimaciones` | Estimacion | Estimaciones de esfuerzo con tareas y semanas |
| `planificacion` | Planificacion | Eventos del calendario semanal |
| `procedures` | Procedure | Procedimientos técnicos con steps |
| `logbook` | Bitacora | Registros de errores con soluciones |
| `formations` | Formacion | Recursos de formación |
| `jenkins` | Jenkins | Jobs Jenkins por proyecto |
| `herramientas` | Herramienta | Catálogo de herramientas |
| `infraestructura` | Infraestructura | Estado de entornos |
| `media_videos` | MediaVideo | Biblioteca de vídeos |
| `peticiones_tareas` | PeticionTarea | Peticiones de tarea al equipo |
| `unete` | Unete | Solicitudes de incorporación |
| `parametritzacio` | Parametritzacio | Parámetros configurables de la app |

---

## 30. Seguridad y sesión

- **Autenticación:** JWT (JSON Web Token) con hash de contraseñas Argon2id.
- **Tokens:** almacenados en `localStorage`, incluidos en cabecera `Authorization: Bearer` en todas las peticiones.
- **Caducidad de sesión:** el sistema detecta tokens expirados y redirige al login.
- **Control de acceso:** el backend verifica el rol del token en cada endpoint protegido.
- **Uploads seguros:** archivos limitados a 100 MB, validación de tipo en el frontend.
- **Email:** las credenciales SMTP se cargan desde variables de entorno, no están hardcodeadas en el código fuente.

---

## 31. Casos de uso frecuentes

### Cómo registrar un error en la bitácora
1. Ir a **Operación y procesos → Bitácora**.
2. Pestaña **"Crear"**.
3. Rellenar contexto, descripción del error y seleccionar entorno.
4. Añadir una o varias soluciones con el botón `+` y describir cada paso.
5. Adjuntar capturas si se desea.
6. Guardar.

### Cómo crear y gestionar un sprint
1. Ir a **Gestión de proyectos → Scrum**.
2. Si no hay sprint activo, pulsar **"Iniciar Sprint"**.
3. Añadir tareas con el formulario superior (título, horas, prioridad, asignado).
4. Mover tarjetas entre columnas según avance (TODO → DOING → DONE).
5. Al terminar el sprint, pulsar **"Finalizar Sprint"**.

### Cómo solicitar una tarea al equipo DevOps
1. Ir a **Contacto → Petición**.
2. Rellenar todos los campos obligatorios (nombre, email, proyecto, código, Jira, DevOps asignado).
3. Pulsar **"Enviar petición"**.
4. El DevOps asignado recibirá un email automático.

### Cómo documentar un procedimiento
1. Ir a **Operación y procesos → Procedimientos**.
2. Pulsar **"Crear"** o el botón `+`.
3. Rellenar título, descripción, tags y responsable.
4. Añadir steps con el botón `+ Añadir step`.
5. Para cada step: título, responsable, descripción e imagen/archivo opcional.
6. Guardar.

### Cómo ver el estado de los entornos
1. Ir a **Infraestructura → Infraestructura**.
2. Cada proyecto muestra un semáforo (verde/amarillo/rojo).
3. Pulsar **"Comprobar"** en cualquier proyecto para forzar una comprobación en tiempo real.

---

*Fin de la guía. Versión generada el 1 de mayo de 2026.*
