# Test Exchange Service

Microservicio REST para realizar conversiones de monedas utilizando tasas de cambio obtenidas desde [ExchangeRate-API](https://www.exchangerate-api.com/).

## Tecnologías utilizadas

- Java 17
- Spring Boot 4.0.6
- Spring Web MVC
- Spring Data JPA
- Spring Cloud OpenFeign
- H2 Database
- Maven
- ExchangeRate-API

## Arquitectura del proyecto

El proyecto utiliza una arquitectura basada en Domain-Driven Design (DDD), organizada en las siguientes capas:

```text
src/main/java/pe/test/exchange/
│
├── application/
│   ├── controller/
│   ├── dto/
│   ├── mapper/
│   ├── port/
│   │   └── out/
│   └── service/
│
├── domain/
│   ├── exception/
│   ├── model/
│   ├── repository/
│   └── service/
│
└── infrastructure/
    ├── config/
    ├── external/
    │   └── dto/
    └── persistence/
        ├── adapter/
        ├── entity/
        └── repository/
```

## Requisitos previos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

- Java JDK 17 o superior.
- Maven (opcional, porque el proyecto incluye Maven Wrapper).
- Una API Key de [ExchangeRate-API](https://www.exchangerate-api.com/).

Puedes verificar la versión de Java ejecutando:

```bash
java -version
```

## Configuración

El proyecto requiere configurar la variable de entorno `EXCHANGE_RATE_API_KEY` para conectarse con ExchangeRate-API.

### Windows PowerShell

```powershell
$env:EXCHANGE_RATE_API_KEY="TU_API_KEY"
```

### Linux / macOS

```bash
export EXCHANGE_RATE_API_KEY="TU_API_KEY"
```

Reemplaza `TU_API_KEY` por tu clave real.

La configuración se encuentra en `application.yaml`:

```yaml
exchange-rate:
  api:
    base-url: https://v6.exchangerate-api.com/v6
    key: ${EXCHANGE_RATE_API_KEY}
```

## Instalación y ejecución

Clona el repositorio:

```bash
git clone URL_DEL_REPOSITORIO
```

Ingresa a la carpeta del proyecto:

```bash
cd test-exchange-service-main
```

### Compilar el proyecto

En Windows:

```powershell
.\mvnw.cmd clean install
```

En Linux / macOS:

```bash
./mvnw clean install
```

### Ejecutar el microservicio

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:

```bash
./mvnw spring-boot:run
```

Por defecto, el servicio estará disponible en:

```text
http://localhost:8080
```

## API REST

### Conversión de monedas

Realiza la conversión de un monto entre dos monedas utilizando el tipo de cambio proporcionado por ExchangeRate-API.

**Endpoint:**

```http
POST /api/conversion
```

**URL completa:**

```text
http://localhost:8080/api/conversion
```

### Request

**Headers:**

```http
Content-Type: application/json
```

**Body:**

```json
{
  "monto": 100,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN"
}
```

### Response

**HTTP Status:**

```http
200 OK
```

**Body:**

```json
{
  "monto": 100,
  "montoConvertido": 347.01,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN",
  "tipoCambio": 3.4701,
  "fechaOperacion": "2026-12-18T16:14:37.7034813"
}
```

> Los valores del tipo de cambio y del monto convertido son ilustrativos. El resultado real dependerá de la tasa obtenida desde el proveedor externo.

### Ejemplo utilizando PowerShell

```powershell
$body = @{
    monto = 100
    monedaOrigen = "USD"
    monedaDestino = "PEN"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/api/conversion" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

### Ejemplo utilizando cURL

```bash
curl -X POST "http://localhost:8080/api/conversion" \
  -H "Content-Type: application/json" \
  -d '{
    "monto": 100,
    "monedaOrigen": "USD",
    "monedaDestino": "PEN"
  }'
```

## Base de datos H2

El proyecto utiliza H2 como base de datos en memoria.

**Consola H2:**

```text
http://localhost:8080/h2-console
```

**Configuración de conexión:**

| Propiedad | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:testdb` |
| User Name | `sa` |
| Password | `password` |
| Driver Class | `org.h2.Driver` |

### Consultar conversiones registradas

```sql
SELECT
    ID,
    MONTO,
    MONEDA_ORIGEN,
    MONEDA_DESTINO,
    TIPO_CAMBIO,
    MONTO_CONVERTIDO,
    FECHA_OPERACION
FROM CONVERSIONS
ORDER BY FECHA_OPERACION DESC;
```

> Al utilizar una base de datos en memoria, los registros se pierden cuando se detiene la aplicación.

## Validaciones

El endpoint valida los datos recibidos:

- El monto es obligatorio.
- El monto debe ser mayor que cero.
- La moneda de origen es obligatoria.
- La moneda de destino es obligatoria.
- Los códigos de moneda deben contener exactamente tres letras.

## Integración externa

El microservicio utiliza Spring Cloud OpenFeign para consumir ExchangeRate-API.

La consulta obtiene las tasas de cambio correspondientes a la moneda de origen y utiliza la tasa de la moneda destino para realizar la conversión.

Cuando la moneda de origen y destino son iguales, el tipo de cambio es `1`, por lo que no se necesita consultar al proveedor externo.

## Seguridad

- No publiques tu API Key en repositorios.
- Configura las credenciales mediante variables de entorno.
- No incluyas archivos con credenciales en Git.
- Si una clave se expone, reemplázala desde el proveedor.

## Autor

Proyecto de implementación de un microservicio de conversión de monedas utilizando Spring Boot y arquitectura DDD.