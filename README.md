# Weather Explorer

A small full-stack app for exploring a public API (OpenWeatherMap): search a
city and see its current weather.

- **Frontend**: React 19 + Vite
- **Backend**: Spring Boot 4.1 (Java 21), Maven — proxies OpenWeatherMap so
  the API key stays server-side
- **Public API**: [OpenWeatherMap](https://openweathermap.org/api) (Geocoding
  + Current Weather)

## Architecture

```
frontend (React, :5173)  --->  backend (Spring Boot, :8080)  --->  OpenWeatherMap API
```

The React app never talks to OpenWeatherMap directly. It calls the Spring
Boot backend at `GET /api/weather?city={city}`, and the backend:

1. Geocodes the city name to coordinates via OpenWeatherMap's Geocoding API.
2. Fetches current weather for those coordinates.
3. Returns a simplified JSON payload to the frontend.

## Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+ and npm
- A free OpenWeatherMap API key: sign up at
  <https://home.openweathermap.org/users/sign_up>, then grab your key from
  <https://home.openweathermap.org/api_keys>. New keys can take a few
  minutes to activate.

## Backend setup

```bash
cd backend
export OPENWEATHER_API_KEY=your-key-here
mvn spring-boot:run
```

The backend starts on <http://localhost:8080>. Without `OPENWEATHER_API_KEY`
set, `/api/weather` returns `503` with a clear error message instead of
failing silently.

Config lives in `backend/src/main/resources/application.yml`:

| Property                     | Env var                      | Default                 |
| ----------------------------- | ----------------------------- | ------------------------ |
| `openweather.api-key`         | `OPENWEATHER_API_KEY`         | _(none, required)_       |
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
  "description": "scattered clouds",
  "icon": "03d"
}
```

**Error responses**

| Status | When                                      |
| ------ | ------------------------------------------ |
| `400`  | `city` is missing or blank                  |
| `404`  | No location found for the given city        |
| `502`  | OpenWeatherMap request failed                |
| `503`  | `OPENWEATHER_API_KEY` is not configured      |

## Building for production

```bash
# Backend jar
cd backend && mvn -DskipTests package

# Frontend static build
cd frontend && npm run build
```
