# RKTech Product Management API

A production-ready Spring Boot application for product management with PostgreSQL, Redis caching, and comprehensive CRUD operations.

## Features

- **Product Management**: Full CRUD operations for products
- **Caching**: Redis-based caching for improved performance
- **Database**: PostgreSQL with JPA/Hibernate
- **Validation**: Comprehensive input validation
- **Pagination**: Support for paginated results
- **Filtering**: Advanced product filtering capabilities
- **Monitoring**: Spring Boot Actuator endpoints
- **Mapping**: MapStruct for DTO-Entity mapping
- **Logging**: Structured logging with appropriate levels

## Technology Stack

- **Spring Boot 4.0.5**
- **Java 25**
- **PostgreSQL** - Primary database
- **Redis** - Caching layer
- **Spring Data JPA** - ORM
- **MapStruct** - DTO mapping
- **Lombok** - Boilerplate reduction
- **Spring Boot Validation** - Input validation

## API Endpoints

### Product Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/product/{id}` | Get product by ID |
| GET | `/api/v1/product/sku/{sku}` | Get product by SKU |
| GET | `/api/v1/product` | Get all products with filtering and pagination |
| GET | `/api/v1/product/active` | Get all active products |
| GET | `/api/v1/product/low-stock` | Get low stock products |
| POST | `/api/v1/product` | Create new product |
| PUT | `/api/v1/product/{id}` | Update product |
| PATCH | `/api/v1/product/{id}/stock` | Update product stock |
| DELETE | `/api/v1/product/{id}` | Delete product |

### Query Parameters for GET /api/v1/product

- `page` - Page number (default: 0)
- `size` - Page size (default: 10)
- `sortBy` - Sort field (default: id)
- `sortDir` - Sort direction: asc/desc (default: asc)
- `name` - Filter by product name (partial match)
- `category` - Filter by product category
- `active` - Filter by active status

## Database Schema

### Products Table

```sql
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INTEGER NOT NULL,
    category VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);
```

## Configuration

### Environment Variables

- `DB_USERNAME` - PostgreSQL username (default: postgres)
- `DB_PASSWORD` - PostgreSQL password (default: password)
- `REDIS_HOST` - Redis host (default: localhost)
- `REDIS_PORT` - Redis port (default: 6379)
- `REDIS_PASSWORD` - Redis password (default: empty)

### Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE rktech_db;
```

2. Update `application.yml` with your database credentials

### Redis Setup

1. Install and start Redis server
2. Update `application.yml` with Redis connection details

## Running the Application

1. Install dependencies:
```bash
mvn clean install
```

2. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Monitoring Endpoints

- `/actuator/health` - Application health
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics
- `/actuator/caches` - Cache information

## Sample API Usage

### Create a Product
```bash
curl -X POST http://localhost:8080/api/v1/product \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "ELEC-001",
    "name": "Smartphone",
    "description": "Latest smartphone model",
    "price": 699.99,
    "stockQuantity": 100,
    "category": "ELECTRONICS",
    "active": true
  }'
```

### Get Products with Pagination
```bash
curl "http://localhost:8080/api/v1/product?page=0&size=5&sortBy=name&sortDir=asc"
```

### Filter Products
```bash
curl "http://localhost:8080/api/v1/product?category=ELECTRONICS&active=true"
```

## Caching Strategy

- **Products by ID**: Cached for 30 minutes
- **Products by SKU**: Cached for 30 minutes
- **All active products**: Cached for 30 minutes
- **Cache eviction**: Automatic on create/update/delete operations

## Development Notes

- Uses Lombok to reduce boilerplate code
- MapStruct for type-safe DTO mapping
- Comprehensive validation using Jakarta Bean Validation
- Transactional service layer with proper isolation
- Structured logging with SLF4J
- Health checks and monitoring endpoints enabled
