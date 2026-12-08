En esta versión de la app se completó la integración con servicios externos y recursos propios del dispositivo manteniendo la arquitectura **MVVM**:

* **Conexión con API REST (Xano + Retrofit):** Se conectó la aplicación a una base de datos real en Xano (`https://x8ki-letl-twmt.n7.xano.io/api:sVx12MDC/`) consumiendo endpoints de tipo `GET`, `POST`, `PATCH` y `DELETE` para cargar el catálogo de trámites, las sedes disponibles y registrar las solicitudes de los usuarios.
* **Recursos Nativos de Android:**
  * **Cámara y Galería:** Dentro del detalle de cada trámite el usuario puede tomar una foto con la cámara o adjuntar una imagen desde su galería para respaldar su cédula o documento.
  * **Notificaciones Locales:** Al confirmar el envío de un trámite, la aplicación genera una notificación en el teléfono avisando que la solicitud fue recibida.
  * **Google Maps:** Visualización de las ubicaciones de nuestras sedes.
* **Pruebas Unitarias:** Se agregaron tests unitarios en `app/src/test/` usando **JUnit 4**, **MockK** y **Coroutines Test** (`NotariaRepositoryTest` e `InicioViewModelTest`) para comprobar tanto el mapeo de datos desde la API como las validaciones del inicio de sesión y registro.
