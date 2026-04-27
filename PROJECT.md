# Customer Support Ticketing System

A comprehensive full-stack application for managing customer support tickets. This system allows customers to create tickets and support agents to manage and respond to them.

## Key Features

- **User Management**: Role-based access control for Customers, Agents, and Admins.
- **Ticket Lifecycle**: Create, assign, update, and close tickets.
- **Real-time Comments**: Communication between customers and support agents on each ticket.
- **Priority & Status**: Categorize tickets by urgency and track their progress.
- **Secure API**: JWT-based authentication and authorization.
- **Automated Migrations**: Database schema management with Flyway.

## Architecture

The project follows a decoupled architecture with a clear separation between the frontend and backend.

- **Frontend**: A modern React application built with Vite and styled with Tailwind CSS.
- **Backend**: A robust Spring Boot application providing a RESTful API.
- **Database**: PostgreSQL for persistent storage, with Flyway for database migrations.
- **Authentication**: JWT-based authentication for secure access to the API.

## Tech Stack

### Backend
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.5
- **Database**: PostgreSQL 15
- **Migration Tool**: Flyway
- **Security**: Spring Security with JWT
- **Documentation**: Springdoc OpenAPI (Swagger)
- **Utilities**: Lombok

### Frontend
- **Framework**: React 18
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **Routing**: React Router DOM
- **API Client**: Axios
- **Icons**: Lucide React

## Database Schema

The database consists of three main tables:

1.  **\_user**: Stores user information.
    - `id` (PK), `email` (Unique), `password`, `full_name`, `role`
2.  **ticket**: Stores ticket details.
    - `id` (PK), `title`, `description`, `status`, `priority`, `customer_id` (FK), `agent_id` (FK), `created_at`, `updated_at`
3.  **comment**: Stores comments on tickets.
    - `id` (PK), `content`, `ticket_id` (FK), `user_id` (FK), `created_at`

### Enumerations

-   **User Roles**: `ROLE_CUSTOMER`, `ROLE_AGENT`, `ROLE_ADMIN`
-   **Ticket Status**: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`
-   **Ticket Priority**: `LOW`, `MEDIUM`, `HIGH`, `URGENT`

## API Endpoints

### Authentication
- `POST /api/v1/auth/register`: Register a new user.
- `POST /api/v1/auth/authenticate`: Authenticate a user and receive a JWT.
- `POST /api/v1/auth/refresh-token`: Refresh an expired JWT.

### Tickets
- `GET /api/v1/tickets`: Retrieve all tickets (accessible by agents/admins, or filtered for customers).
- `GET /api/v1/tickets/{id}`: Retrieve details of a specific ticket.
- `POST /api/v1/tickets`: Create a new ticket (Customer only).
- `PATCH /api/v1/tickets/{id}`: Update a ticket's status or details (Agent/Admin only).
- `GET /api/v1/tickets/{id}/comments`: Retrieve all comments for a ticket.
- `POST /api/v1/tickets/{id}/comments`: Add a comment to a ticket.

## Setup Instructions

### Prerequisites
- Docker and Docker Compose
- Java 17 (optional, for local development)
- Node.js 18+ (optional, for local development)

### Running with Docker Compose
The easiest way to run the entire system is using Docker Compose:

```bash
docker-compose up --build
```

- **Frontend**: http://localhost:3000
- **Backend**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html

### Local Development

#### Backend
1. Navigate to the `backend` directory.
2. Ensure you have a PostgreSQL instance running.
3. Update `src/main/resources/application.yml` with your database credentials.
4. Run the application using Maven:
   ```bash
   ./mvnw spring-boot:run
   ```

#### Frontend
1. Navigate to the `frontend` directory.
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run dev
   ```
   The application will be available at http://localhost:5173.
