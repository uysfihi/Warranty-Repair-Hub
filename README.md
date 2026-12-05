# Warranty Repair Hub

A full-stack web application built with Vue 3 and Spring Boot 3, designed for managing product warranties and tracking repair requests.

## Core Features

- **Authentication & Security**: Stateless authentication using JWT, password encryption with BCrypt, global route guards, and Axios 401 interceptors for auto-logout.
- **Product Management**: Multi-condition paginated queries with dynamic tab categorization (All / Expiring Soon / Expired).
- **Repair Request Management**: Strict state-machine workflow (Pending -> In Progress -> Completed) preventing status rollback; cascade validation to prevent the deletion of products with active repair requests.
- **Cloud Storage**: Integrated with Supabase Storage for uploading and previewing repair photo evidence.
- **Data Dashboard**: Interactive data visualization (doughnut & bar charts) powered by ECharts.
- **Notifications**: Dynamic global notification bell alerting users to warranties expiring within 30 days.

## Tech Stack

- **Frontend**: Vue 3 (Composition API), Vue Router, Element Plus, ECharts, Axios
- **Backend**: Java 17, Spring Boot 3, Spring Security, MyBatis, PageHelper, MySQL
- **Storage**: Supabase Storage (Cloud-native Object Storage)
- **Deployment**: Consolidated single executable JAR (Fat Jar) for zero-config deployment

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+

### Installation & Run

1. **Database Setup**: Create a MySQL database and import the schema.
2. **Backend Configuration**: Update the database credentials and Supabase URL/Key in `src/main/resources/application.yml`.
3. **Build & Run the Backend**:
   ```bash
   mvn clean package -DskipTests
   java -jar target/warranty-repair-hub-0.0.1-SNAPSHOT.jar
