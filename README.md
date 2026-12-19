# URL Shortening and Analytics Platform

A Java-based URL shortening and analytics platform built using **Spring Boot, Spring Cloud Gateway, MongoDB and Redis**. This platform allows users to create short URLs, redirect visitors, manage existing links and monitor URL performance through analytics APIs.

---

## Project Highlights

- Microservice-based backend architecture using Spring Cloud Gateway.
- Persistent ID generation using MongoDB atomic counters.
- Database-level duplicate short-code prevention.
- Redis caching for faster URL retrieval.
- Click-event tracking and analytics.
- REST APIs for complete URL management.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Cloud Gateway | API routing and gateway |
| MongoDB | Persistent data storage |
| Redis | URL caching and click counters |
| Maven | Build and dependency management |
| Docker | Running MongoDB and Redis |

---

## Project Architecture

The application follows a microservice-based architecture.

- **Gateway (Port 8080):** Receives incoming requests and routes them to the application.
- **Application (Port 8081):** Handles URL creation, redirection, URL management and analytics.
- **MongoDB:** Stores URL records, counters and click-event history.
- **Redis:** Caches shortened URL mappings and maintains click counters.

### Project Structure

```text
URL-Shortener/
│
├── gateway/
│   └── Spring Cloud Gateway
│
├── application/
│   └── Spring Boot Application
│       ├── controllers/
│       ├── services/
│       ├── repositories/
│       ├── models/
│       └── resources/
│
└── README.md
```

---

## Key Features

### URL Shortening
- Converts long URLs into short URLs.
- Generates unique short codes.
- Redirects users to the original destination.

### Persistent ID Generation
- Uses MongoDB-backed atomic counters to generate IDs.
- Maintains ID sequence across application restarts.

### Duplicate Short-Code Protection
- Uses a unique MongoDB index on the `shortCode` field.
- Prevents duplicate short codes from being stored.

### Redis Caching
- Uses Redis to cache URL mappings.
- Retrieves cached URLs before querying MongoDB.
- Reduces repeated database lookups.

### Click Tracking
- Records individual URL click events.
- Maintains click counters using Redis.
- Synchronizes click counts with MongoDB periodically.

### URL Management
- View all shortened URLs.
- Update the destination of an existing short URL.
- Delete shortened URLs and their associated cache entries and click history.

### URL Analytics
- Retrieve total URL and click counts.
- View clicks for individual short URLs.
- Identify top-performing URLs.
- View daily click trends.

---

## REST API Endpoints

The application exposes the following REST APIs.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/urls/shorten` | Create a shortened URL |
| GET | `/api/urls` | Retrieve all shortened URLs |
| PUT | `/api/urls/{shortCode}` | Update an existing URL |
| DELETE | `/api/urls/{shortCode}` | Delete a shortened URL |
| GET | `/api/analytics/overview` | Retrieve total URLs and clicks |
| GET | `/api/analytics/clicks?shortCode={code}` | Get clicks for a specific URL |
| GET | `/api/analytics/top` | Retrieve top-performing URLs |
| GET | `/api/analytics/daily` | Retrieve daily click trends |

### Example API Requests

**1. Create a short URL**

```http
POST http://localhost:8081/api/urls/shorten
Content-Type: application/json

{
  "longUrl": "https://www.example.com"
}
```

**2. Retrieve all URLs**

```http
GET http://localhost:8081/api/urls
```

**3. Update a URL**

```http
PUT http://localhost:8081/api/urls/3
Content-Type: application/json

{
  "longUrl": "https://www.google.com"
}
```

**4. Delete a URL**

```http
DELETE http://localhost:8081/api/urls/3
```

**5. Retrieve analytics overview**

```http
GET http://localhost:8081/api/analytics/overview
```

**6. Redirect using a short URL**

```http
GET http://localhost:8080/{shortCode}
```

---

## Database Design

### MongoDB Collections

| Collection | Purpose |
|---|---|
| `urls` | Stores shortened URLs and click counts |
| `counters` | Maintains persistent ID sequences |
| `click_events` | Stores individual click-event records |

### Redis Storage

Redis maintains:
- Short-code to original-URL mappings.
- Individual URL click counters.

The application uses a cache-aside approach: it checks Redis first and retrieves the URL from MongoDB when the cache does not contain it.

---

## Installation and Setup

### Prerequisites

- Java Development Kit
- Docker Desktop
- Git
- Maven Wrapper (included in the project)

### Step 1: Clone the repository

```bash
git clone <your-repository-url>
cd URL-Shortener
```

### Step 2: Start MongoDB and Redis

Run Docker Desktop, then execute:

```bash
docker run -d --name urlshortener-mongo -p 27017:27017 mongo:latest

docker run -d --name urlshortener-redis -p 6379:6379 redis:alpine
```

### Step 3: Configure the MongoDB unique index

After MongoDB starts, create the unique index:

```bash
docker exec -it urlshortener-mongo mongosh --quiet urlshortener --eval 'db.urls.createIndex({shortCode:1},{unique:true})'
```

### Step 4: Start the application

Open a terminal inside the `application` directory:

```powershell
$env:MONGODB_URI="mongodb://localhost:27017/urlshortener"
.\mvnw.cmd spring-boot:run
```

The application runs on port **8081**.

### Step 5: Start the gateway

Open another terminal inside the `gateway` directory:

```powershell
.\mvnw.cmd spring-boot:run
```

The gateway runs on port **8080**.

---

## Future Enhancements

- Develop a web-based analytics dashboard.
- Add user authentication and authorization.
- Implement URL expiration.
- Add more detailed analytics and reporting.
- Deploy the application to a cloud platform.
- Introduce URL expiration functionality.
- Add QR code generation for shortened URLs
- Support bulk URL shortening
- Integrate malicious URL detection.
