# TP1: FastAPI + PostgreSQL REST API

A simple REST API built with FastAPI and PostgreSQL demonstrating CRUD operations.

## Features

- User management with CRUD operations
- PostgreSQL database integration
- Pydantic schemas for data validation
- Automatic API documentation
- Database migrations with Alembic

## Setup

1. Create a virtual environment:
```bash
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
```

2. Install dependencies:
```bash
pip install -r requirements.txt
```

3. Set up environment variables:
```bash
cp .env.example .env
# Edit .env with your database credentials
```

4. Run database migrations:
```bash
alembic upgrade head
```

5. Start the server:
```bash
uvicorn main:app --reload
```

## API Documentation

Once running, visit:
- Swagger UI: http://localhost:8000/docs
- ReDoc: http://localhost:8000/redoc

## API Endpoints

- `GET /users/` - Get all users
- `POST /users/` - Create a new user
- `GET /users/{user_id}` - Get a specific user
- `PUT /users/{user_id}` - Update a user
- `DELETE /users/{user_id}` - Delete a user

## Database Schema

Users table:
- id (Primary Key)
- email (Unique)
- username (Unique)
- full_name
- is_active
- created_at
- updated_at
