# Tienda Backend 

Backend REST para la gestión de una tienda (productos, usuarios, facturas y carga masiva de productos desde CSV), desarrollado con **Spring Boot 4** y **Java 21/24**.

---

## 🚀 Tecnologías utilizadas

- **Java 21** (compilación) / **Java 24** (ejecución en desarrollo)
- **Spring Boot 4.0.1**
  - Spring Web MVC (API REST)
  - Spring Data JPA + Hibernate
  - Spring Security + JWT (JJWT 0.12.5)
- **MySQL 8** (base de datos principal)
- **MapStruct 1.5.5** (mapeo Entity ↔ DTO)
- **Lombok** (getters, setters, constructores)
- **OpenCSV 5.9** (procesamiento de archivos CSV)
- **H2** (base de datos en memoria para pruebas)
- **JUnit 6 + Mockito 5 + AssertJ** (pruebas unitarias e integración)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)

---

##  Estructura del proyecto

```text
src/
├── main/
│   ├── java/com/tienda/backend/
│   │   ├── controller/        # Endpoints REST
│   │   ├── dto/               # Objetos de transferencia de datos
│   │   ├── entity/            # Entidades JPA
│   │   ├── exception/         # Excepciones personalizadas y GlobalExceptionHandler
│   │   ├── mapper/            # Mappers MapStruct
│   │   ├── repository/        # Repositorios Spring Data JPA
│   │   ├── security/          # Configuración de seguridad, JWT y filtros
│   │   ├── service/           # Lógica de negocio (interfaces e implementaciones)
│   │   └── utils/             # Constantes y utilidades
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/tienda/backend/
    │   ├── repository/        # Pruebas de integración con H2 (@DataJpaTest)
    │   ├── service/impl/      # Pruebas unitarias con Mockito
    │   └── TiendaBackendApplicationTests.java
    └── resources/
        └── application-test.properties
```

---

##  Configuración y ejecución

### 1. Requisitos previos
- Java 21 o superior
- MySQL 8 en ejecución
- Variables de entorno configuradas (ver abajo)

### 2. Variables de entorno necesarias
Crea un archivo `.env` o configura en tu sistema:

```properties
DB_USERNAME=tu_usuario_mysql
DB_PASSWORD=tu_password_mysql
JWT_SECRET_KEY=tu_clave_secreta_base64
JWT_EXPIRATION=3600000
```

### 3. Crear la base de datos
```sql
CREATE DATABASE tienda_backend CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 4. Ejecutar la aplicación
```bash
# En Linux / macOS / Git Bash
./mvnw spring-boot:run

# En Windows (CMD / PowerShell)
mvnw.cmd spring-boot:run
```

La API estará disponible en: `http://localhost:8080`

---

##  Seguridad y roles

El proyecto usa **JWT** con dos roles:

| Rol | Descripción |
| :--- | :--- |
| `ADMIN` | Acceso total (gestión de usuarios, productos, facturas, carga CSV) |
| `USER` | Acceso a sus propias facturas y datos |

### Endpoints públicos
- `POST /auth/login` → Obtener token JWT
- `POST /auth/registrar` → Registrar nuevo usuario (rol USER)

### Endpoints protegidos
- `/productos/**` → Solo `ADMIN`
- `/usuarios/**` → Solo `ADMIN`
- `/facturas/**` → `ADMIN` y `USER` (filtrado por propietario)
- `/detalles-factura/**` → Solo `ADMIN`
- `/productos/importaciones/**` → Solo `ADMIN`

---

##  Principales endpoints

### Autenticación
- `POST /auth/login` — Iniciar sesión y obtener JWT
- `POST /auth/registrar` — Registrar usuario

### Productos
- `GET /productos` — Listar productos
- `POST /productos` — Crear producto
- `PUT /productos/{id}` — Actualizar producto
- `DELETE /productos/{id}` — Eliminar producto (solo si no tiene facturas)
- `POST /productos/importaciones` — Subir CSV para carga masiva
- `GET /productos/importaciones/{id}` — Consultar estado de carga

### Facturas
- `GET /facturas` — Listar facturas (ADMIN: todas; USER: propias)
- `POST /facturas` — Crear factura
- `PUT /facturas/{id}` — Actualizar factura
- `DELETE /facturas/{id}` — Eliminar factura

### Detalles de factura
- `POST /detalles-factura` — Agregar detalle
- `POST /detalles-factura/lista` — Agregar lista de detalles

### Usuarios
- `GET /usuarios` — Listar usuarios (ADMIN)
- `GET /usuarios/{id}/facturas` — Usuario con facturas
- `GET /usuarios/{id}/facturas/detalles` — Usuario con facturas y detalles
- `PUT /usuarios/{id}` — Actualizar usuario
- `DELETE /usuarios/{id}` — Eliminar usuario

---

## Pruebas

El proyecto incluye pruebas unitarias e integración:

### Pruebas unitarias (Mockito)
- `ProductoServiceImplTest`: cubre los 6 métodos de `ProductoServiceImpl`
- Más pruebas pendientes para otros services (`DetalleFacturaServiceImpl`, `FacturaServiceImpl`, `UsuarioServiceImpl`)

### Pruebas de integración (H2)
- `ICargaCsvRepositoryTest`: verifica consultas con `JOIN FETCH`
- `TiendaBackendApplicationTests`: `contextLoads` con perfil `test`

### Ejecutar todas las pruebas
```bash
./mvnw test
```

### Ejecutar una prueba específica
```bash
./mvnw test -Dtest=ProductoServiceImplTest
```

---

##  Licencia

Este proyecto es de uso educativo y personal. Puedes adaptarlo según tus necesidades.

---

##  Autor

**Edwin A. Ruiz Ocampo**

 `Ingeniero de Sistemas | En proceso 7mo semestre`
 
 `Universidad de Antioquia`
- GitHub: [@EdwinRuiz0511](https://github.com/EdwinRuiz0511)
- Email: eruiz1545@gmail.com
