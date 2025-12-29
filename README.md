# Fastest Delivery Path Service

A Spring Boot REST API service that computes the fastest delivery routes between cities using Dijkstra's shortest path algorithm.

## Features

- Find the fastest delivery route between any two cities
- Automatically create cities when adding roads
- Handle complex road networks with cycles and multiple paths
- Case-insensitive city name queries
- Persistent storage with PostgreSQL

## Technology Stack

- **Language**: Kotlin 1.9.22
- **Framework**: Spring Boot 3.2.3
- **Database**: PostgreSQL 15
- **Build Tool**: Gradle 8.7
- **JDK**: 17

## Prerequisites

- **JDK 17** or higher
- **Docker** and **Docker Compose**

## Getting Started

### 1. Start the Database

```bash
docker-compose up -d
```

This starts PostgreSQL with the following configuration:
- Database: `delivery_db`
- User: `user`
- Password: `password`
- Port: `5432`

### 2. Build the Application

```bash
./gradlew clean build
```

### 3. Run the Application

```bash
java -jar build/libs/fastest-delivery-path-0.0.1-SNAPSHOT.jar
```

Or use Gradle:
```bash
./gradlew bootRun
```

The API will be available at `http://localhost:8080`

## API Documentation

### Create Roads

**Endpoint**: `POST /roads`

Creates roads in the network. Cities are created automatically if they don't exist.

**Request**:
```bash
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[
    {"fromCity":"Jakarta","toCity":"Bandung","travelTimeMinutes":180},
    {"fromCity":"Bandung","toCity":"Semarang","travelTimeMinutes":240},
    {"fromCity":"Semarang","toCity":"Surabaya","travelTimeMinutes":210}
  ]'
```

**Response**:
```json
[
  {
    "id": 1,
    "fromCity": {"id": 1, "name": "Jakarta"},
    "toCity": {"id": 2, "name": "Bandung"},
    "travelTimeMinutes": 180
  }
]
```

### Find Fastest Route

**Endpoint**: `POST /routes/fastest`

Computes the fastest delivery path between two cities.

**Request**:
```bash
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"Jakarta","destinationCity":"Surabaya"}'
```

**Success Response** (HTTP 200):
```json
{
  "pathCities": ["Jakarta", "Bandung", "Semarang", "Surabaya"],
  "pathRoads": [
    {
      "fromCity": "Jakarta",
      "toCity": "Bandung",
      "travelTimeMinutes": 180
    },
    {
      "fromCity": "Bandung",
      "toCity": "Semarang",
      "travelTimeMinutes": 240
    },
    {
      "fromCity": "Semarang",
      "toCity": "Surabaya",
      "travelTimeMinutes": 210
    }
  ],
  "totalTravelTimeMinutes": 630
}
```

**Error Response** (HTTP 404):
```json
{
  "error": "No route found between Jakarta and NewYork."
}
```

## Example Usage

### Basic Shortest Path

```bash
# Create a network with two possible paths
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[
    {"fromCity":"CityA","toCity":"CityB","travelTimeMinutes":100},
    {"fromCity":"CityB","toCity":"CityD","travelTimeMinutes":100},
    {"fromCity":"CityA","toCity":"CityC","travelTimeMinutes":50},
    {"fromCity":"CityC","toCity":"CityD","travelTimeMinutes":50}
  ]'

# Find the fastest route (chooses A→C→D = 100min instead of A→B→D = 200min)
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"CityA","destinationCity":"CityD"}'
```

### Graph with Cycles

```bash
# Create roads with a cycle
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[
    {"fromCity":"Paris","toCity":"London","travelTimeMinutes":10},
    {"fromCity":"London","toCity":"Berlin","travelTimeMinutes":10},
    {"fromCity":"Berlin","toCity":"Paris","travelTimeMinutes":5}
  ]'

# The algorithm handles cycles correctly
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"Paris","destinationCity":"Berlin"}'
```

### Case-Insensitive Queries

```bash
# Create road
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[{"fromCity":"NewYork","toCity":"Boston","travelTimeMinutes":200}]'

# Query with different cases (all work)
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"NEWYORK","destinationCity":"boston"}'
```

## Testing

Run all tests:
```bash
./gradlew test
```

### Test Structure

**Unit Tests** (`src/test/kotlin/com/pfs/delivery/service/`):
- `RouteServiceTest.kt` - Tests for shortest path algorithm
- `RoadServiceTest.kt` - Tests for road creation logic
- Uses Mockito to mock dependencies

**Integration Tests** (`src/test/kotlin/com/pfs/delivery/controller/`):
- `RouteControllerIntegrationTest.kt` - Tests for route finding endpoints
- `RoadControllerIntegrationTest.kt` - Tests for road management endpoints
- Uses TestRestTemplate with real PostgreSQL database

## Architecture

The application follows a layered architecture:

- **Controller Layer**: REST endpoints for managing roads and finding routes
- **Service Layer**: Business logic and Dijkstra's algorithm implementation
- **Repository Layer**: JPA repositories for database access
- **Model Layer**: City and Road entities

## Algorithm

Uses **Dijkstra's Algorithm** to find the shortest path between cities:
- Time Complexity: O((V + E) log V) where V = cities, E = roads
- Space Complexity: O(V + E)

The algorithm handles cycles, multiple paths, and disconnected graphs correctly.

## Stopping the Application

Stop the application: Press `Ctrl+C`

Stop the database:
```bash
docker-compose down
```

## License

Created for the PFS internship assignment.