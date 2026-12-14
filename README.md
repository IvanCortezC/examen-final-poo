# ☕ Cafetería – Gestión de la carta de bebidas

Aplicación de escritorio (JavaFX) para administrar la carta de una cafetería: **cafés, tés y jugos naturales**.
Los datos se guardan en una base de datos **Oracle** que corre en Docker.

---

## 1. Contexto de negocio

Una cafetería necesita mantener su carta de bebidas ordenada: qué se vende, a qué precio, en qué tamaño,
si es fría o caliente y qué características especiales tiene cada bebida. Antes esto se llevaba "a mano";
este sistema lo centraliza y evita errores de ingreso (precios en cero, volúmenes absurdos, datos vacíos).

**Qué resuelve el sistema**

- Registrar, consultar, modificar y eliminar bebidas (CRUD).
- Manejar tres tipos de bebida, cada uno con sus propios datos:

| Tipo | Datos propios |
|------|---------------|
| **Café** | tipo de café (Espresso, Latte, Capuccino) y si lleva leche |
| **Té** | variedad (Negro, Verde, Rooibos) y si es orgánico |
| **Jugo natural** | fruta, si lleva azúcar, frutas por vaso y gramos de azúcar |

- Datos comunes a todas: descripción, volumen (ml), precio y si es fría. El **tamaño** (Pequeño / Mediano / Grande) se calcula según el volumen.
- Validar los datos antes de guardarlos, marcando en rojo los campos con error.
- Buscar una bebida por su ID y filtrar la tabla en vivo.

---

## 2. Funcionalidades de la aplicación

- **Tabla de bebidas**: al seleccionar una fila, el formulario se carga con sus datos (modo edición). Se puede ordenar por cualquier columna.
- **Guardar / Actualizar / Eliminar / Limpiar**: botones de colores (verde, azul, rojo, gris). Actualizar y eliminar piden confirmación.
- **Buscar por ID**: escribe un ID y presiona *Buscar* (o Enter). El dato se consulta en la base y se muestra en una ventana de información.
- **Filtro**: cuadro de texto (busca en descripción, tipo, detalle, temperatura y tamaño; no distingue tildes ni mayúsculas) y selector de tipo (Todos / Café / Té / Jugo natural).
- **Validaciones con feedback visual**: los campos incorrectos se pintan de rojo, muestran un tooltip con el motivo y aparece un cuadro con el detalle de todos los errores.
- **Campos dinámicos**: al elegir *Jugo natural* aparecen los campos de frutas por vaso y gramos de azúcar.

### Reglas de validación

| Campo | Regla |
|-------|-------|
| Descripción | obligatoria, máximo 100 caracteres |
| Volumen | número mayor a 0 y hasta 1000 ml |
| Precio | número mayor a 0 y hasta 100000 |
| Tipo de café / variedad / fruta | debe ser una opción de la lista |
| Frutas por vaso (jugo) | entero entre 1 y 10 |
| Gramos de azúcar (jugo) | entre 0 y 50. Si **no** lleva azúcar deben ser 0; si **sí** lleva, mayor a 0 |

Las reglas se validan en dos capas: en el **Controller** (feedback visual al usuario) y en los **setters del modelo** (el modelo nunca queda en un estado inválido).

---

## 3. Arquitectura

Patrón **MVC** con capas de acceso a datos:

```
Vista (FXML + CSS)  →  Controller  →  Repository  →  DAO  →  Oracle DB
                          ↓
                       Modelo (Bebida ← Cafe | Te | JugoNatural)
```

```
src/main/java/com/duoc/cafeteria
├── BebidasApplication.java     # Ventana principal (Stage), título, tamaño, CSS e ícono
├── Launcher.java               # Punto de entrada (útil para ejecutar desde el IDE)
├── controller/                 # BebidasController: eventos, validaciones, tabla, filtro
├── model/                      # Bebida (abstracta), Cafe, Te, JugoNatural
├── repository/                 # BebidasRepository (+Impl)
├── dao/                        # BebidasDao (+Impl): SQL con PreparedStatement
└── database/                   # ConexionDB: conexión y preparación de la tabla
src/main/resources/com/duoc/cafeteria
├── bebidas-view.fxml           # Diseño de la pantalla
├── styles.css                  # Estilos (colores, botones, tabla)
└── logo.png / icono.png        # Imágenes
database/script-bd.sql          # Script SQL de la tabla (opcional)
docker-compose.yml              # Oracle Database Free
```

Se usa una **única tabla `bebidas`** con una columna discriminadora `tipo` (`cafe`, `te`, `jugo`).

---

## 4. Requisitos previos

| Herramienta | Versión | Para qué |
|-------------|---------|----------|
| **JDK** | 17 o superior (probado con 21) | compilar y ejecutar |
| **Docker Desktop** (o Docker Engine + Compose) | reciente | levantar Oracle |
| **Conexión a internet** (primera vez) | – | descargar la imagen de Oracle y las dependencias de Maven |

No necesitas instalar Maven: el proyecto incluye el *Maven Wrapper* (`mvnw` / `mvnw.cmd`).
El driver de Oracle (`ojdbc17`) y JavaFX se descargan solos desde el `pom.xml`.

---

## 5. Configuración y ejecución paso a paso

### Paso 1 – Levantar Oracle en Docker

```bash
docker compose up -d
```

La primera vez descarga la imagen y Oracle tarda **1 a 3 minutos** en quedar listo. Para saber cuándo:

```bash
docker compose ps                 # el estado debe pasar a "healthy"
docker logs -f oracle-free        # espera el mensaje: DATABASE IS READY TO USE!
```

### Paso 2 – Revisar los datos de conexión

Están en `src/main/java/com/duoc/cafeteria/database/ConexionDB.java` y coinciden con `docker-compose.yml`:

| Dato | Valor |
|------|-------|
| URL | `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| Usuario | `system` |
| Contraseña | `TuPassword123` (variable `ORACLE_PWD` en `docker-compose.yml`) |

Si cambias la contraseña en el `docker-compose.yml`, cámbiala también en `ConexionDB.java`.

### Paso 3 – La tabla se prepara sola

Al iniciar, la aplicación ejecuta `ConexionDB.inicializarBaseDeDatos()`:

- Si la tabla `bebidas` **no existe**, la crea y carga 9 bebidas de ejemplo (3 cafés, 3 tés y 3 jugos).
- Si **ya existe** (de una versión anterior sin jugos), le agrega las columnas que falten, **sin borrar tus datos**.

Si prefieres hacerlo manualmente, ejecuta `database/script-bd.sql` en SQL Developer o DBeaver.
También puedes probar solo la conexión ejecutando el `main` de `ConexionDB` desde el IDE.

### Paso 4 – Ejecutar la aplicación

```bash
# Linux / macOS
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

(Si tienes Maven instalado, también sirve `mvn clean javafx:run`.)
Desde un IDE (IntelliJ), ejecuta la clase `com.duoc.cafeteria.Launcher`.

### Pruebas unitarias

```bash
./mvnw test
```

Prueban las validaciones del modelo (`JugoNatural`, `Cafe`, `Te`). No necesitan la base de datos.

---

## 6. Solución de problemas

| Síntoma | Causa probable | Qué hacer |
|---------|----------------|-----------|
| Al abrir aparece *Error SQL … Connection refused* / `ORA-12541` | Oracle no está corriendo o aún está iniciando | `docker compose ps`; espera a que esté *healthy* |
| `ORA-01017: invalid username/password` | La contraseña no coincide | Alinear `ORACLE_PWD` con `PASS` en `ConexionDB.java`. Si cambiaste `ORACLE_PWD` después del primer arranque: `docker compose down -v` y volver a levantar (**borra los datos**) |
| `ORA-12514` (servicio no encontrado) | Oracle todavía no termina de iniciar | Esperar y reintentar |
| `UnsupportedClassVersionError` o errores al iniciar JavaFX | JDK demasiado antiguo | Usar JDK 17 o superior |
| El puerto 1521 está ocupado | Otro Oracle local | Detenerlo o cambiar el puerto en `docker-compose.yml` y la URL |

Para empezar de cero (borra todos los datos):

```bash
docker compose down -v
docker compose up -d
```

---

## 7. Tecnologías

Java · JavaFX 21 · Maven · Oracle Database Free (Docker) · JDBC (`ojdbc17`) · JUnit 5
