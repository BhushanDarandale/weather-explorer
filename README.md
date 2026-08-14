# Weather Explorer

A small full-stack app for exploring a public API (Open-Meteo): search a
city and see its current weather.

- **Frontend**: React 19 + Vite
- **Backend**: Spring Boot 4.1 (Java 21), Maven — proxies Open-Meteo
- **Public API**: [Open-Meteo](https://open-meteo.com/) (Geocoding +
  Forecast), no API key required

## Architecture

```
frontend (React, :5173)  --->  backend (Spring Boot, :8080)  --->  Open-Meteo API
```

The React app never talks to Open-Meteo directly. It calls the Spring Boot
backend at `GET /api/weather?city={city}`, and the backend:

1. Geocodes the city name to coordinates via Open-Meteo's Geocoding API.
2. Fetches current weather for those coordinates via Open-Meteo's Forecast
   API.
3. Returns a simplified JSON payload to the frontend.

## Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+ and npm

No API key or account sign-up is needed — Open-Meteo's non-commercial API is
free and open.

## Backend setup

```bash
cd backend
mvn spring-boot:run
```

The backend starts on <http://localhost:8080>.

Config lives in `backend/src/main/resources/application.yml`:

| Property                     | Env var                      | Default                 |
| ----------------------------- | ----------------------------- | ------------------------ |
| `app.cors.allowed-origins`    | `APP_CORS_ALLOWED_ORIGINS`    | `http://localhost:5173`  |

## Frontend setup

```bash
cd frontend
cp .env.example .env   # VITE_API_BASE_URL, defaults to http://localhost:8080
npm install
npm run dev
```

The frontend starts on <http://localhost:5173>. Enter a city name and submit
to fetch live weather from the backend.

## API

### `GET /api/weather?city={city}`

**200 OK**

```json
{
  "city": "Pune",
  "country": "IN",
  "latitude": 18.5204,
  "longitude": 73.8567,
  "temperatureC": 28.4,
  "feelsLikeC": 30.1,
  "humidity": 65,
  "windSpeedMs": 3.6,
  "description": "Partly cloudy",
  "icon": "partly-cloudy-day"
}
```

**Error responses**

| Status | When                                      |
| ------ | ------------------------------------------ |
| `400`  | `city` is missing or blank                  |
| `404`  | No location found for the given city        |
| `502`  | Open-Meteo request failed                    |

## Building for production

```bash
# Backend jar
cd backend && mvn -DskipTests package

# Frontend static build
cd frontend && npm run build
```
