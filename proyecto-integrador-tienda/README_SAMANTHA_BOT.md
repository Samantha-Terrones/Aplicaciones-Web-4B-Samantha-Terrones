# Sistema Distribuido de Gestión de Tienda con Bot de Telegram

**Alumna:** Samantha Terrones Moreno  
**Grupo:** 4B — Aplicaciones Web  
**Repositorio:** `Aplicaciones-Web-4B-Samantha-Terrones`
**Basic Auth:** 
1.**user:** admin
2.**pass:**1234
---

## 1. Descripción General y Arquitectura

Este proyecto implementa una arquitectura distribuida compuesta por tres módulos independientes que se comunican mediante HTTP/REST y persisten la información en una base de datos relacional en la nube:

```text
+-------------------+       HTTPS / REST (JSON)      +-----------------------------------+
|  Bot de Telegram  | -----------------------------> |   Servicio Principal (Java 21)    |
|  (Java / Local)   |   Basic Auth + CRUD Productos  |   Spring Boot + Spring Data JPA   |
+-------------------+                                +-----------------+-----------------+
                                                                       |
                                              +------------------------+------------------------+
                                              |                                                 |
                                              v HTTPS / REST (GET)                              v JDBC / SSL
                                +-------------+-------------+                     +-------------+-------------+
                                |  Servicio Auxiliar (Node) |                     |   Base de Datos MySQL     |
                                |  Express — Regla Negocio  |                     |   (Aiven Cloud Database)  |
                                +---------------------------+                     +---------------------------+
```

### Componentes del sistema
1. **Servicio Principal (`servicio-principal`):** API REST desarrollada con Spring Boot 3.4, Spring Security (Basic Auth) y Spring Data JPA. Gestiona categorías y productos, valida datos de entrada y consulta al servicio auxiliar antes de persistir cada producto.
2. **Servicio Auxiliar (`servicio-auxiliar`):** Microservicio desarrollado en Node.js con Express. Encapsula la regla de negocio para calcular el porcentaje de descuento según la categoría del producto y devolver el precio final rebajado.
3. **Bot de Telegram (`bot-telegram`):** Cliente conversacional en Java que permite consultar categorías, listar productos, buscar detalles por ID y registrar nuevos productos desde Telegram consumiendo el Servicio Principal.
4. **Base de Datos (`MySQL` en Aiven):** Instancia administrada en la nube con conexión cifrada (`sslMode=REQUIRED`).

---

## 2. URLs de Despliegue en la Nube (Render)

* **Servicio Principal (Spring Boot + Docker):**  
  `https://aplicaciones-web-4b-samantha-terrones.onrender.com`
* **Servicio Auxiliar (Node.js / Express):**  
  `https://servicio-descuentos-samantha.onrender.com`

---

## 3. Regla de Negocio del Servicio Auxiliar

El servicio auxiliar expone el endpoint `GET /api/descuento?precio={valor}&categoria={nombre}` y aplica descuentos automáticos normalizando tildes y mayúsculas:

| Categoría | Porcentaje de Descuento |
| :--- | :---: |
| `tecnologia` / `electronica` | **15%** |
| `ropa` | **30%** |
| `juguetes` | **25%** |
| `alimentos` | **10%** |
| *Cualquier otra categoría nueva* | **10%** *(por defecto)* |

> **Tolerancia a fallos:** Si el servicio auxiliar tarda en responder o no está disponible, el servicio principal captura la excepción y registra el producto con `0%` de descuento para evitar interrupciones en el servicio.

---

## 4. Endpoints de la API Principal

Las operaciones de lectura (`GET`) son públicas. Las operaciones de escritura (`POST`, `PUT`, `DELETE`) requieren **Basic Auth**.

| Método | Endpoint | Autenticación | Descripción | Códigos HTTP |
| :--- | :--- | :---: | :--- | :---: |
| `GET` | `/api/categorias` | Pública | Lista todas las categorías registradas | `200 OK` |
| `POST` | `/api/categorias` | Basic Auth | Crea una nueva categoría | `201 Created`, `400`, `401` |
| `GET` | `/api/categorias/{id}/productos` | Pública | Lista los productos pertenecientes a una categoría | `200 OK`, `404 Not Found` |
| `GET` | `/api/productos` | Pública | Lista todos los productos con su descuento aplicado | `200 OK` |
| `GET` | `/api/productos/{id}` | Pública | Obtiene el detalle de un producto por su ID | `200 OK`, `404 Not Found` |
| `POST` | `/api/productos` | Basic Auth | Crea un producto calculando su descuento en Node.js | `201 Created`, `400`, `401`, `404` |

### Ejemplo de cuerpo JSON para crear un producto (`POST /api/productos`)
```json
{
  "nombre": "Laptop Pro",
  "precio": 15000.00,
  "categoriaId": 1
}
```

### Ejemplo de respuesta (`201 Created`)
```json
{
  "id": 1,
  "nombre": "Laptop Pro",
  "precio": 15000.0,
  "porcentajeDescuento": 15,
  "precioFinal": 12750.0,
  "categoria": "Electronica"
}
```

---

## 5. Variables de Entorno Configuradas

### Servicio Principal (Render)
| Variable | Descripción | Ejemplo / Valor |
| :--- | :--- | :--- |
| `DB_HOST` | Host del servidor MySQL en Aiven | `mysql-xxxx.aivencloud.com` |
| `DB_PORT` | Puerto asignado por Aiven | `18542` |
| `DB_NAME` | Nombre de la base de datos | `defaultdb` |
| `DB_USER` | Usuario de conexión | `avnadmin` |
| `DB_PASS` | Contraseña de Aiven | `********` |
| `API_USER` | Usuario para Basic Auth | `admin` |
| `API_PASS` | Contraseña para Basic Auth | `1234` |
| `AUX_URL` | URL pública del servicio auxiliar | `https://servicio-descuentos-samantha.onrender.com` |
| `PORT` | Puerto del contenedor en Render | `8080` |

### Bot de Telegram (`ClienteApi.java` / `Main.java`)
* `URL_BASE`: `https://aplicaciones-web-4b-samantha-terrones.onrender.com`
* `BOT_TOKEN`: Token generado por `@BotFather` en Telegram.

---

## 6. Comandos del Bot de Telegram

* `categorias` — Muestra el catálogo de categorías disponibles con su ID.
* `listar` — Lista todos los productos registrados con su precio base, porcentaje de descuento y precio final.
* `buscar <id>` — Consulta el detalle completo de un producto específico (ejemplo: `buscar 1`).
* `agregar <nombre>, <precio>, <idCategoria>` — Registra un producto nuevo en la nube (ejemplo: `agregar Laptop, 15000, 1`).

---

## 7. Ejecución Local (Opcional)

1. **Servicio Auxiliar:**
   ```bash
   cd proyecto-integrador-tienda/servicio-auxiliar
   npm install
   node app.js
   ```
2. **Servicio Principal:**
   ```bash
   cd proyecto-integrador-tienda/servicio-principal
   ./mvnw spring-boot:run
   ```
3. **Bot de Telegram:**
   Ejecutar la clase `bot.Main` desde IntelliJ IDEA apuntando `URL_BASE` al servicio desplegado en Render.