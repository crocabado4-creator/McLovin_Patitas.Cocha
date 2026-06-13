# PatitasCocha

Catálogo de mascotas en adopción — **Android (Kotlin + Jetpack Compose)** + **Firebase** (Auth, Realtime Database, Storage, FCM).

## Listo para usar (tu configuración actual)

| Elemento | Valor |
|----------|--------|
| App Android | `com.example.patitascocha` |
| `google-services.json` | `app/google-services.json` ✓ |
| Proyecto Firebase | `patitascocha-a05d7` |
| Realtime Database | `https://patitascocha-a05d7-default-rtdb.firebaseio.com` |

La app lee proyecto, RTDB y Storage **desde tu `google-services.json`** (no hace falta cambiar URLs en código).

### Pasos rápidos

1. Abre el proyecto en **Android Studio** → **Sync Gradle** → **Run**.
2. En [Firebase Console](https://console.firebase.google.com/) del proyecto **patitascocha-a05d7**:
   - **Authentication** → Correo/Contraseña **ON**
   - **Realtime Database** → publicar `docs/database.rules.json`
   - **Storage** → publicar `docs/storage.rules`
3. Sigue la checklist completa: **[docs/CHECKLIST_CUMPLIMIENTO.md](docs/CHECKLIST_CUMPLIMIENTO.md)**

---

## Historias de usuario (todas implementadas)

### HU1 — Registro e inicio de sesión
- Email/contraseña, roles **adoptante** y **rescatista**
- Perfil en `usuarios/{uid}`, sesión persistente

### HU2 — Publicación de mascotas (rescatista)
- Publicar, **editar**, **eliminar** con hasta 3 fotos (Storage)
- RTDB: `mascotas` + `mascotas_por_rescatista`

### HU3 — Catálogo (adoptante)
- Mascotas `disponible`, filtros **especie** y **tamaño**, detalle

### HU4 — Postulaciones
- **Adoptante:** formulario, mis postulaciones, cancelar
- **Rescatista:** aprobar, rechazar, **marcar adopción completada** (`adoptado`)
- Índices: `postulaciones_por_adoptante`, `postulaciones_por_mascota`
- Notificaciones locales (RTDB) + token FCM en `usuarios/{uid}/fcm_token`

---

## Estructura del proyecto

```
app/
├── google-services.json          ← tu archivo de Firebase
└── src/main/java/com/patitascocha/
    ├── data/                     # Repositorios + FirebaseProvider
    ├── ui/auth/                  # HU1
    ├── ui/mascota/               # HU2
    ├── ui/catalogo/              # HU3
    ├── ui/postulacion/           # HU4
    ├── ui/home/
    └── notifications/

docs/
├── database-schema.json
├── database.rules.json
├── storage.rules
├── CHECKLIST_CUMPLIMIENTO.md
└── fcm-cloud-function.example.js
```

## Esquema y reglas

- Datos: `docs/database-schema.json`
- Reglas RTDB: `docs/database.rules.json`
- Reglas Storage: `docs/storage.rules`

**Importante:** cada vez que actualices reglas en el repo, **publícalas también** en Firebase Console.
