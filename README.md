# API de Conversión de Monedas

Microservicio desarrollado con Spring Boot que permite convertir montos entre 
distintas monedas utilizando una API externa, con almacenamiento de historial y 
optimización mediante cache.

## Instrucciones de Ejecución

Sigue estos pasos para levantar el entorno completo (API, Redis).

**Clonar el repositorio:**

```bash
git clone https://github.com/jcumar/conversion-app.git
cd conversion-app
```

**Levantar el sistema:**

Asegúrate de tener instalado Docker y Docker Compose. Luego ejecuta:

```bash
docker compose up --build
```

*Este comando compila el proyecto, descarga las imágenes necesarias
y despliega todos los servicios.*


## Tecnologías utilizadas

- Java 21+
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database (en memoria)
- Redis (cache)
- WebClient (consumo de API externa)
- Lombok

## Arquitectura

El proyecto sigue una arquitectura en capas:

```bash
controller/
service/
repository/
client/        # Integración con API externa
entity/
dto/
config/
```

## API Externa

Se utiliza Frankfurter API para obtener tasas de cambio en tiempo real:

```bash
https://api.frankfurter.app/v2
```

### Endpoints

**Convertir moneda**

POST `/api/v1/convert`

**Request**

```bash
{
    "from": "USD",
    "to": "EUR",
    "amount": 100
}
```

**Response**

```bash
{
    "from": "USD",
    "to": "EUR",
    "originalAmount": 100,
    "convertedAmount": 92.5,
    "rate": 0.925,
    "timestamp": "2026-05-04T10:00:00"
}
```

**Historial de conversiones**

GET `/api/v1/history`

Devuelve las últimas 10 conversiones realizadas, ordenadas por fecha descendente.

## Validaciones

- from y to no pueden ser null o vacíos
- from y to deben ser códigos válidos ISO 4217
- amount debe ser mayor a 0

## Manejo de errores

El sistema maneja los siguientes casos:

| Error         | Descripción |
|:--------------| :--- |
| 400 Bad Request | Datos inválidos |

## Cache (Redis)

Se implementa cache para optimizar llamadas a la API externa.

**Características:**

- Cache por par de monedas (USD:EUR)
- TTL: 10 minutos
- Evita llamadas repetidas a la API externa

**Ejemplo de clave:**

```bash
exchangeRates::USD:EUR
```

## Persistencia

Se utiliza H2 Database en memoria.

Entidad: `ConversionRecord`

**Campos:**

- id
- fromCurrency
- toCurrency
- originalAmount
- convertedAmount
- rate
- timestamp

## Consola H2

Disponible en:

```bash
http://localhost:8080/h2-console
```

## Pruebas

Puedes probar el endpoint con:

- Postman
- cURL

```bash
curl -X POST http://localhost:8080/api/v1/convert \
-H "Content-Type: application/json" \
-d '{"from":"USD","to":"EUR","amount":100}'
```

## Consideraciones importantes

- Si Redis no está disponible:
    - La aplicación sigue funcionando (fail-open strategy)
    - El cache queda deshabilitado temporalmente
- El historial se pierde al reiniciar (base en memoria)

## Posibles mejoras

- Manejo de errores más robusto
- Rate Limiting
- Retry automático en API externa
- Persistencia en base de datos real (PostgreSQL)