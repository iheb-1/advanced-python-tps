# Phone Accessories Management System

A comprehensive Spring Boot and Next.js application for managing phone accessories, brands, and categories with PostgreSQL database and Redis caching.

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Deployment](#deployment)
- [Development](#development)
- [Contributing](#contributing)
- [License](#license)

## 🎯 Project Overview

The Phone Accessories Management System is a full-stack web application designed to manage inventory of phone accessories, including cases, chargers, cables, and more. The system provides comprehensive CRUD operations, real-time inventory tracking, and advanced search capabilities.

### Key Objectives

- **Inventory Management**: Track phone accessories, brands, and categories
- **Performance Optimization**: Redis caching for improved read operations
- **User Experience**: Modern, responsive Next.js frontend
- **Data Integrity**: Robust validation and error handling
- **Testing Coverage**: Comprehensive unit, integration, and E2E tests

## 🏗️ Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Next.js       │    │  Spring Boot    │    │   PostgreSQL    │
│   Frontend      │◄──►│   Backend       │◄──►│   Database      │
│   (Port 3000)   │    │   (Port 8080)   │    │   (Port 5432)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │      Redis      │
                       │     Cache       │
                       │   (Port 6379)   │
                       └─────────────────┘
```

### Components

- **Frontend**: Next.js 14 with TypeScript, Tailwind CSS, and React Query
- **Backend**: Spring Boot 3.2 with Java 17
- **Database**: PostgreSQL 15 with JPA/Hibernate
- **Cache**: Redis for performance optimization
- **Testing**: JUnit 5, Mockito, TestContainers, Cypress

## ✨ Features

### Core Features

- **Accessory Management**
  - Create, read, update, delete accessories
  - Advanced search and filtering
  - Stock tracking and low-stock alerts
  - Price range filtering
  - SKU management

- **Brand Management**
  - Complete CRUD operations for brands
  - Brand-specific accessory views
  - Contact information and website links

- **Category Management**
  - Hierarchical category organization
  - Category-based accessory filtering
  - Descriptive category information

### Advanced Features

- **Caching**: Redis-based caching for improved performance
- **Pagination**: Efficient data pagination for large datasets
- **Validation**: Comprehensive input validation and error handling
- **Search**: Full-text search across multiple fields
- **Responsive Design**: Mobile-friendly interface
- **Real-time Updates**: Live inventory status updates

### Analytics & Reporting

- **Dashboard**: Overview statistics and metrics
- **Low Stock Alerts**: Automatic notifications for inventory management
- **Brand/Category Analytics**: Accessory counts and distribution

## 🛠️ Technology Stack

### Backend

- **Framework**: Spring Boot 3.2.5
- **Language**: Java 17
- **Database**: PostgreSQL 15
- **ORM**: Spring Data JPA with Hibernate
- **Cache**: Redis 7
- **Documentation**: SpringDoc OpenAPI 3
- **Testing**: JUnit 5, Mockito, TestContainers

### Frontend

- **Framework**: Next.js 14
- **Language**: TypeScript
- **Styling**: Tailwind CSS 3.4
- **State Management**: React Query
- **Forms**: React Hook Form
- **Icons**: Lucide React
- **Testing**: Jest, React Testing Library, Cypress

### Development Tools

- **Build**: Maven (Backend), npm (Frontend)
- **Code Quality**: ESLint, Prettier
- **Version Control**: Git
- **CI/CD**: Ready for GitHub Actions/Jenkins

## 📋 Prerequisites

### Required Software

- **Java**: JDK 17 or higher
- **Node.js**: Version 18 or higher
- **PostgreSQL**: Version 15 or higher
- **Redis**: Version 7 or higher
- **Maven**: Version 3.8 or higher
- **Git**: For version control

### System Requirements

- **RAM**: Minimum 4GB, recommended 8GB
- **Storage**: Minimum 2GB free space
- **OS**: Windows 10/11, macOS 10.15+, or Linux

## 🚀 Installation

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/phone-accessories-management.git
cd phone-accessories-management
```

### 2. Database Setup

#### PostgreSQL Setup

```sql
-- Create database
CREATE DATABASE phone_accessories;

-- Create user (optional)
CREATE USER phone_accessories_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE phone_accessories TO phone_accessories_user;
```

#### Redis Setup

```bash
# Install Redis (Ubuntu/Debian)
sudo apt-get install redis-server

# Start Redis service
sudo systemctl start redis-server
sudo systemctl enable redis-server

# Verify Redis is running
redis-cli ping
```

### 3. Backend Configuration

```bash
# Navigate to backend directory
cd phone-accessories-management

# Update application.properties
# Edit src/main/resources/application.properties with your database credentials

# Build and run the application
mvn clean install
mvn spring-boot:run
```

### 4. Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Create environment file
echo "NEXT_PUBLIC_API_URL=http://localhost:8080/api" > .env.local

# Run the development server
npm run dev
```

### 5. Database Initialization

The application will automatically create the database schema and populate it with sample data on first startup.

## ⚙️ Configuration

### Backend Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/phone_accessories
spring.datasource.username=your_username
spring.datasource.password=your_password

# Redis Configuration
spring.redis.host=localhost
spring.redis.port=6379

# Cache Configuration
spring.cache.type=redis
spring.cache.redis.time-to-live=300000
```

### Frontend Configuration

Create `.env.local` in the frontend directory:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## 📚 API Documentation

### Base URL

```
http://localhost:8080/api
```

### Authentication

Currently, the API does not require authentication. This can be added in future versions.

### Endpoints

#### Accessories

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/accessories` | Get all accessories (paginated) |
| GET | `/accessories/all` | Get all accessories (non-paginated) |
| GET | `/accessories/{id}` | Get accessory by ID |
| POST | `/accessories` | Create new accessory |
| PUT | `/accessories/{id}` | Update accessory |
| DELETE | `/accessories/{id}` | Delete accessory |
| GET | `/accessories/search?name={name}` | Search accessories by name |
| GET | `/accessories/brand/{brandId}` | Get accessories by brand |
| GET | `/accessories/category/{categoryId}` | Get accessories by category |
| GET | `/accessories/low-stock?threshold={threshold}` | Get low stock items |

#### Brands

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/brands` | Get all brands |
| GET | `/brands/{id}` | Get brand by ID |
| POST | `/brands` | Create new brand |
| PUT | `/brands/{id}` | Update brand |
| DELETE | `/brands/{id}` | Delete brand |

#### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/categories` | Get all categories |
| GET | `/categories/{id}` | Get category by ID |
| POST | `/categories` | Create new category |
| PUT | `/categories/{id}` | Update category |
| DELETE | `/categories/{id}` | Delete category |

### Interactive Documentation

Visit `http://localhost:8080/swagger-ui.html` for interactive API documentation.

## 🗄️ Database Schema

### Entity Relationship Diagram

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│   Brands    │       │ Accessories │       │ Categories  │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id (PK)     │◄──────│ id (PK)     │──────►│ id (PK)     │
│ name        │       │ name        │       │ name        │
│ description │       │ price       │       │ description │
│ website_url │       │ stock       │       │             │
│ contact_email│      │ description │       │             │
│             │       │ type        │       │             │
│             │       │ color       │       │             │
│             │       │ material    │       │             │
│             │       │ weight_grams│       │             │
│             │       │ image_url   │       │             │
│             │       │ sku         │       │             │
│             │       │ brand_id    │       │             │
│             │       │ category_id │       │             │
└─────────────┘       └─────────────┘       └─────────────┘
```

### Tables

#### Brands
- `id`: Primary key
- `name`: Brand name (unique, required)
- `description`: Brand description
- `website_url`: Brand website URL
- `contact_email`: Contact email address

#### Categories
- `id`: Primary key
- `name`: Category name (unique, required)
- `description`: Category description

#### Accessories
- `id`: Primary key
- `name`: Accessory name (required)
- `price`: Price (required, positive)
- `stock`: Stock quantity (required, non-negative)
- `description`: Accessory description
- `type`: Accessory type
- `color`: Color
- `material`: Material
- `weight_grams`: Weight in grams
- `image_url`: Image URL
- `sku`: Stock Keeping Unit (unique)
- `brand_id`: Foreign key to Brands
- `category_id`: Foreign key to Categories

## 🧪 Testing

### Backend Tests

#### Unit Tests

```bash
# Run all unit tests
mvn test

# Run specific test class
mvn test -Dtest=BrandServiceTest

# Run with coverage report
mvn test jacoco:report
```

#### Integration Tests

```bash
# Run integration tests
mvn test -Dtest="*IntegrationTest"

# Run all tests (unit + integration)
mvn verify
```

### Frontend Tests

#### Unit Tests

```bash
# Navigate to frontend directory
cd frontend

# Run unit tests
npm test

# Run tests in watch mode
npm run test:watch

# Generate coverage report
npm run test:coverage
```

#### E2E Tests

```bash
# Install Cypress (first time only)
npx cypress install

# Open Cypress test runner
npm run cypress:open

# Run E2E tests headlessly
npm run cypress:run
```

### Test Coverage

- **Backend**: >90% code coverage
- **Frontend**: >85% code coverage
- **E2E**: Critical user journeys covered

## 🚀 Deployment

### Production Deployment

#### Backend Deployment

1. **Build the application**:
   ```bash
   mvn clean package -Pprod
   ```

2. **Docker Deployment**:
   ```dockerfile
   # Dockerfile
   FROM openjdk:17-jre-slim
   COPY target/phone-accessories-1.0.0.jar app.jar
   EXPOSE 8080
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```

3. **Environment Variables**:
   ```env
   DATABASE_URL=jdbc:postgresql://your-db-host:5432/phone_accessories
   DATABASE_USERNAME=your_username
   DATABASE_PASSWORD=your_password
   REDIS_HOST=your-redis-host
   REDIS_PORT=6379
   ```

#### Frontend Deployment

1. **Build the application**:
   ```bash
   cd frontend
   npm run build
   ```

2. **Deploy to Vercel/Netlify**:
   ```bash
   # Vercel
   npm i -g vercel
   vercel --prod
   
   # Netlify
   npm i -g netlify-cli
   netlify deploy --prod --dir=.next
   ```

### Docker Compose

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: phone_accessories
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  backend:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - postgres
      - redis
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/phone_accessories
      SPRING_REDIS_HOST: redis

  frontend:
    build: ./frontend
    ports:
      - "3000:3000"
    depends_on:
      - backend

volumes:
  postgres_data:
```

## 💻 Development

### Code Structure

```
phone-accessories-management/
├── src/
│   ├── main/
│   │   ├── java/com/iset/phoneaccessories/
│   │   │   ├── entities/          # JPA entities
│   │   │   ├── repositories/      # Data access layer
│   │   │   ├── services/          # Business logic
│   │   │   ├── controllers/       # REST controllers
│   │   │   └── config/            # Configuration classes
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       └── data.sql
│   └── test/                      # Test classes
├── frontend/
│   ├── src/
│   │   ├── app/                   # Next.js app directory
│   │   ├── components/            # React components
│   │   ├── lib/                   # Utility functions
│   │   └── types/                 # TypeScript types
│   ├── cypress/                   # E2E tests
│   └── public/                    # Static assets
├── pom.xml                        # Maven configuration
└── README.md                      # This file
```

### Development Guidelines

1. **Code Style**: Follow Java and TypeScript conventions
2. **Commits**: Use conventional commit messages
3. **Branching**: Feature branches with pull requests
4. **Testing**: Write tests for new features
5. **Documentation**: Update documentation for changes

### Useful Commands

#### Backend
```bash
# Start application in development mode
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Generate API documentation
mvn spring-boot:run
# Visit http://localhost:8080/swagger-ui.html
```

#### Frontend
```bash
# Start development server
npm run dev

# Build for production
npm run build

# Start production server
npm start

# Lint code
npm run lint
```

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. **Open** a Pull Request

### Contribution Guidelines

- Follow the existing code style
- Add tests for new features
- Update documentation
- Ensure all tests pass
- Write clear commit messages

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:

- **Email**: support@phone-accessories.com
- **Issues**: [GitHub Issues](https://github.com/your-username/phone-accessories-management/issues)
- **Documentation**: [Wiki](https://github.com/your-username/phone-accessories-management/wiki)

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Next.js team for the amazing React framework
- PostgreSQL and Redis communities
- All contributors and users of this project

---

**Happy Coding! 🎉**
