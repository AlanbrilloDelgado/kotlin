# Cambios a la app Reply

## 1. Visuales
- **Paleta nueva "Rosa mexicano"** (tema claro y oscuro) en `ui/theme/Color.kt`, con un color amarillo para las estrellas.
- **Tipografía completa** en `ui/theme/Type.kt`: títulos con serif y textos en sans-serif.
- **Esquinas más redondeadas** con el nuevo `ui/theme/Shape.kt` (se aplica en `Theme.kt`).
- **Ícono nuevo**: un sobre con un globito de "responder" (`res/drawable/ic_launcher_*.xml` y los `.webp` de `mipmap-*` para Android 7).

## 2. Funcionalidad
- **Favoritos**: estrella en cada correo de la lista y en el detalle.
- **Leído / no leído**: los correos sin leer van en negritas con un puntito; al abrirlos se marcan como leídos. En el detalle hay un botón para volver a marcarlos como no leídos. La navegación muestra cuántos correos sin leer hay en cada bandeja.
- **Eliminar**: botón de bote de basura en el detalle (y en Spam), con diálogo de confirmación.
- **Mover a Recibidos** desde Spam ahora sí mueve el correo.
- **Búsqueda**: barra arriba de la lista; busca en asunto, mensaje, remitente y destinatario.
- **Redactar**: botón "Redactar" (botón flotante en celular, en la barra lateral en tablet, en el menú en pantallas grandes). Desde ahí se puede enviar (queda en Enviados) o guardar como borrador (con validación de correos).
- **Responder / Responder a todos / Continuar redactando** abren la ventana de redactar con los datos ya llenos.

Archivos nuevos: `ui/ComposeEmailDialog.kt` y `ui/EmailText.kt`.
El `ReplyViewModel` ahora guarda una copia editable de los correos y tiene las funciones nuevas.

## 3. Datos
- Toda la app y los correos de ejemplo están en español (`res/values/strings.xml`).
- Contactos con nombres nuevos y 2 cuentas nuevas (Coordinación Académica y Daniela Robles).
- 4 correos nuevos: un recordatorio de proyecto final, una invitación al cine, un borrador y un spam.
