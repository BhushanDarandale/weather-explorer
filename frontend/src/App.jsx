import { useState } from 'react'
import './App.css'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

const WEATHER_ICONS = {
  'clear-day': '☀️',
  'clear-night': '🌙',
  'partly-cloudy-day': '⛅',
  'partly-cloudy-night': '☁️',
  cloudy: '☁️',
  fog: '🌫️',
  drizzle: '🌦️',
  rain: '🌧️',
  snow: '❄️',
  thunderstorm: '⛈️',
  unknown: '🌡️',
}

function WeatherCard({ weather }) {
  return (
    <div className="weather-card">
      <div className="weather-card-header">
        <h2>
          {weather.city}
          {weather.country ? `, ${weather.country}` : ''}
        </h2>
        {weather.icon && (
          <span className="weather-icon" role="img" aria-label={weather.description}>
            {WEATHER_ICONS[weather.icon] ?? WEATHER_ICONS.unknown}
          </span>
        )}
      </div>
      <p className="temperature">{Math.round(weather.temperatureC)}°C</p>
      <p className="description">{weather.description}</p>
      <dl className="details">
        <div>
          <dt>Feels like</dt>
          <dd>{Math.round(weather.feelsLikeC)}°C</dd>
        </div>
        <div>
          <dt>Humidity</dt>
          <dd>{weather.humidity}%</dd>
        </div>
        <div>
          <dt>Wind</dt>
          <dd>{weather.windSpeedMs} m/s</dd>
        </div>
      </dl>
    </div>
  )
}

function App() {
  const [city, setCity] = useState('')
  const [weather, setWeather] = useState(null)
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const trimmedCity = city.trim()
    if (!trimmedCity) return

    setLoading(true)
    setError(null)
    setWeather(null)

    try {
      const response = await fetch(
        `${API_BASE_URL}/api/weather?city=${encodeURIComponent(trimmedCity)}`,
      )
      const data = await response.json()

      if (!response.ok) {
        throw new Error(data.message ?? 'Something went wrong')
      }

      setWeather(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="app">
      <h1>Weather Explorer</h1>
      <p className="subtitle">
        A React + Spring Boot app exploring the Open-Meteo public API.
      </p>

      <form onSubmit={handleSubmit} className="search-form">
        <input
          type="text"
          value={city}
          onChange={(event) => setCity(event.target.value)}
          placeholder="Search a city, e.g. Pune"
          aria-label="City"
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Searching…' : 'Search'}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {weather && <WeatherCard weather={weather} />}
    </main>
  )
}

export default App
