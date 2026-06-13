# Checklist — PatitasCocha cumple con todo

Marca cada ítem en Firebase Console y en tu PC antes de probar la app.

## Archivo local (ya hecho por ti)

- [x] `app/google-services.json` descargado de Firebase
- [x] `package_name` en JSON: **com.example.patitascocha**
- [x] `applicationId` en `app/build.gradle.kts`: **com.example.patitascocha**
- [x] Proyecto: **patitascocha-a05d7**

## Firebase Console — obligatorio

### 1. Authentication
- [ ] Proveedor **Correo/Contraseña** → **Habilitado**

### 2. Realtime Database
- [ ] Base de datos creada (URL: `https://patitascocha-a05d7-default-rtdb.firebaseio.com`)
- [ ] Pestaña **Reglas** → copiar y publicar contenido de `docs/database.rules.json`

### 3. Storage (fotos de mascotas)
- [ ] Storage **iniciado** — bucket: `gs://patitascocha-a05d7.firebasestorage.app`
- [ ] Pestaña **Reglas** → copiar y publicar `docs/storage.rules`

### 4. Cloud Messaging (opcional push remoto)
- [ ] Cloud Messaging activo (el token se guarda solo en `usuarios/{uid}/fcm_token`)
- [ ] Para push con app cerrada: desplegar `docs/fcm-cloud-function.example.js` (Cloud Functions)

## Android Studio

1. Abrir carpeta `Patitas.Cocha`
2. **Sync Project with Gradle Files**
3. **Build → Rebuild Project**
4. Ejecutar en dispositivo o emulador con **Google Play**
5. Aceptar permiso de **notificaciones** (Android 13+)

## Funcionalidades implementadas (probar en orden)

| HU | Adoptante | Rescatista |
|----|-----------|------------|
| HU1 | Registro / login con rol adoptante | Registro / login con rol rescatista |
| HU2 | — | Publicar, editar y eliminar mascotas con fotos |
| HU3 | Catálogo + filtros especie/tamaño | — |
| HU4 | Postular, ver y cancelar postulaciones | Aprobar, rechazar, completar adopción |

## Si algo falla

| Error | Solución |
|-------|----------|
| Permission denied | Republicar reglas RTDB y Storage |
| No conecta a Firebase | Verificar `google-services.json` en `app/` y Sync Gradle |
| Fotos no suben | Activar Storage y reglas de `docs/storage.rules` |
| App antigua instalada | Desinstalar versión previa e instalar de nuevo (`com.example.patitascocha`) |

## Estructura RTDB esperada

Ver `docs/database-schema.json` (usuarios, mascotas, postulaciones, índices).
