# Inmobiliaria Aurora

Aplicación con catálogo público y panel administrativo. El listado, registro y
edición de propiedades utilizan Jakarta Faces (JSF), CDI y Bootstrap. El
listado usa BootsFaces para actualizar el inventario y permite eliminar
propiedades con confirmación.
El dashboard presenta métricas.

Inicio, catálogo, detalles, contactos, usuarios y métricas consultan MySQL mediante
los DAO. Las propiedades se guardan con Jakarta Persistence e Hibernate. El login
valida cuentas activas de la tabla `usuarios` y los mensajes del
formulario de contacto se guardan en `contactos`. No se utilizan datos de ejemplo.

## Entorno

NetBeans con Ant y JDK 21, Tomcat 11 y MySQL.
Jakarta Faces 4.1.1, Weld 6.0.3.Final, Connector/J y Bootstrap 5.3.8 incluidos.

## Configuración JDBC

El esquema está en `database/inmobiliaria.sql`.
Copiar `config/database.example.properties` a `config/database.local.properties`
y completar las credenciales únicamente en el archivo local ignorado por Git.

Se admite `-Dinmobiliaria.config=RUTA_AL_ARCHIVO`, `INMOBILIARIA_CONFIG`
o `conf/inmobiliaria.properties` dentro de CATALINA_BASE.
Las variables `INMOBILIARIA_DB_USER` y `INMOBILIARIA_DB_PASSWORD` permiten suministrar
las credenciales mediante el entorno. No publicar valores reales.

## Construcción y ejecución

Con JDK 21, Maven 3.9 y acceso a Maven Central:

```powershell
mvn clean verify
```

El WAR se genera en `target/avance-proyecto-final-inmobiliaria.war`.
Maven ejecuta las pruebas unitarias de validación, hash de contraseñas y exportación a Excel sin conectarse a MySQL.
Los resultados se escriben en `target/surefire-reports/`.

Para construir con NetBeans y Ant, restaurar las bibliotecas locales con
`./tools/restore-dependencies.ps1`. Registrar JDK 21 y Tomcat 11 en NetBeans
y ejecutar Clean and Build / Run.
Desde consola con Ant y las propiedades de NetBeans configurados:

```powershell
ant clean dist
```

Verificar las dependencias:

```powershell
./tools/restore-dependencies.ps1 -VerifyOnly
```

Restaurar solamente las dependencias ausentes o incorrectas:

```powershell
./tools/restore-dependencies.ps1 -JavaHome 'RUTA_AL_JDK_21'
```

`tools/dependencies.properties` fija versiones y SHA-256. `PrepareWeld.java`
prepara Weld para Tomcat 11 y es utilizado por el restaurador.

## Acceso

Inicio: `/avance-proyecto-final-inmobiliaria/index.jsp`.
Catálogo: `/avance-proyecto-final-inmobiliaria/propiedades`.
Acceso administrativo: `/avance-proyecto-final-inmobiliaria/login`.
Las rutas `/admin` requieren la sesión administrativa.

### Contraseñas y roles

Las contraseñas se almacenan con PBKDF2-HMAC-SHA256, 600 000 iteraciones y
una sal aleatoria por cuenta. Una cuenta activa con contraseña anterior
se convierte al iniciar sesión correctamente. Conserva su contraseña y
rol. Las cuentas que todavía no han iniciado sesión conservan el formato
anterior. La aplicación guarda el hash en la columna existente
`usuarios.password`, por lo que la migración no requiere cambiar el esquema.

| Rol | Permisos |
| --- | --- |
| `ADMIN` | Consultar el panel, contactos y usuarios, y registrar, editar o eliminar propiedades. |
| `ASESOR` | Consultar el panel, los contactos y el inventario JSF sin modificar datos. |

El rol se toma de MySQL al iniciar sesión. Para aplicar un cambio de rol
a una cuenta que ya tiene sesión, cerrar la sesión e iniciar una nueva.

### API REST de propiedades

En el listado JSF, **Abrir inventario interactivo** lleva a la vista que
usa AJAX con jQuery. El servidor conserva las validaciones del formulario
de propiedades y las aplica antes de escribir en MySQL.

| Método | Ruta dentro del contexto | Resultado |
| --- | --- | --- |
| GET | `/admin/api/propiedades` | 200 y lista de propiedades. |
| GET | `/admin/api/propiedades/{id}` | 200 y propiedad, o 404 si no existe. |
| POST | `/admin/api/propiedades` | 201, propiedad creada y cabecera `Location`. |
| PUT | `/admin/api/propiedades/{id}` | 200 y propiedad actualizada, o 404 si no existe. |

Ambos roles pueden consultar. Para escribir, se requiere sesión de
`ADMIN`, un cuerpo JSON UTF-8 y la cabecera `X-CSRF-Token` que envía
la vista. Un error de datos devuelve 400, la falta de sesión devuelve
401 y la falta de autorización devuelve 403. Los errores de la API
incluyen un campo `mensaje`.

Para la imagen y la eliminación se usa el listado JSF. Al editar desde
la API se conserva la imagen guardada.

### Persistencia y restauración

`src/conf/persistence.xml` define la unidad `inmobiliaria` con transacciones
locales. Hibernate administra la entidad `Propiedad` sobre la tabla existente
`propiedades`. El catálogo, la administración JSF y la API comparten el DAO.
La conexión usa la configuración JDBC del proyecto y conserva el control de
acceso a la base aislada de pruebas. El esquema se instala desde
`database/inmobiliaria.sql`. JPA tiene deshabilitada la generación de esquema.

Con los clientes MySQL 8 disponibles, se puede respaldar y verificar la base
aislada `inmobiliaria_apf2_test`. El comando usa un perfil de autenticación
de MySQL configurado con `mysql_config_editor`. La cuenta debe tener permiso
de lectura en la base de pruebas y permiso para crear la base de restauración.

```powershell
./tools/validar-restauracion.ps1 -LoginPath inmobiliaria-pruebas
```

Si los clientes no están en el PATH, indica su carpeta con `-BinMySql`.
El script crea una base nueva con nombre `inmobiliaria_restauracion_…`, restaura
el SQL y compara la estructura y los datos con un nuevo volcado. La comparación
normaliza la declaración redundante del juego de caracteres cuando MySQL la
hace explícita. El script también calcula el SHA-256 del respaldo original.
Deja los archivos en `target/respaldos/` y conserva la base restaurada para
revisar el resultado.

### Reporte de propiedades

Las cuentas `ADMIN` pueden abrir **Reportes** desde el panel y filtrar
el inventario por estado y operación. **Descargar Excel** exporta los
filtros aplicados con Apache POI. El archivo incluye las hojas **Resumen**
y **Detalle**, con cantidades, precios y áreas como valores numéricos.

### Librerías de apoyo

| Librería | Uso en el aplicativo |
| --- | --- |
| Apache POI | Genera las hojas de resumen y detalle en Excel. |
| Guava | Agrupa el inventario del reporte en una tabla por estado y operación. |
| Apache Commons Lang | Normaliza el texto de propiedades, los filtros del reporte y el formulario de contacto. |
| Logback | Registra en la consola de Tomcat el ingreso por rol, las escrituras de la API, los envíos de contacto, las exportaciones y sus errores. |

### Despliegue del WAR

1. Comprueba que MySQL tenga el esquema de `database/inmobiliaria.sql` y
   que exista una cuenta de acceso al panel con el rol que corresponda.
2. Ejecuta `mvn verify` con JDK 21. El WAR queda en
   `target/avance-proyecto-final-inmobiliaria.war`.
3. Configura Tomcat 11 con el archivo JDBC externo indicado arriba. Puedes
   pasar su ubicación en `CATALINA_OPTS` con
   `-Dinmobiliaria.config="C:/ruta/inmobiliaria.properties"`.
4. Copia el WAR al directorio `webapps` de la instancia y comprueba el inicio
   en `/avance-proyecto-final-inmobiliaria/inicio`.

Para verificar con la base aislada, configura también
`-Dinmobiliaria.test=true -Dinmobiliaria.database=inmobiliaria_apf2_test`.
El usuario de MySQL debe tener acceso a esa base. Consulta el registro
de arranque y las operaciones en la consola o en la salida del servicio de Tomcat.
