# Smart Support – Customer Support Ticket Classification and Resolution System

A full-stack Java Spring Boot and DevOps Laboratory application that automatically classifies customer support tickets, calculates their priority using configurable keyword rules, routes them to the appropriate support department, and provides an interactive admin dashboard with reports and a complete CI/CD pipeline.

---

## Problem Statement

Organizations receive a high volume of customer complaints and technical requests every day. Manually reading, categorizing, prioritizing, and routing each ticket to the right team slows down response times and leads to inconsistent handling of urgent issues.

## Objectives

- Automatically classify incoming support tickets into **Technical**, **Billing**, **Account**, or **Service** categories by analyzing the subject and description.
- Automatically assign each ticket to the corresponding department (**Technical Support**, **Finance Support**, **Account Support**, or **Customer Service**).
- Automatically calculate ticket priority (**Critical**, **High**, **Medium**, **Low**) using configurable keyword rules.
- Persist all tickets in an embedded file-based **H2 database** across application restarts.
- Provide a clean, responsive admin web dashboard for ticket submission, search, filtering, status resolution, and analytics.
- Automate build, testing, static code analysis, and artifact publishing using **Maven**, **JUnit 5**, **Mockito**, **Jenkins**, **SonarQube**, and **JFrog Artifactory**.

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 3.2.5, Spring Web, Spring Data JPA, Bean Validation, Maven |
| **Database** | H2 Database (file-based persistent storage + H2 web console) |
| **Frontend** | HTML5, CSS3, JavaScript (ES6+), Bootstrap 5, Chart.js |
| **Testing** | JUnit 5, Mockito, Spring Boot Test, MockMvc, JaCoCo |
| **DevOps** | Git, GitHub, Maven, Jenkins, SonarQube, SonarScanner, JFrog Artifactory |

---

## Features

1. **Admin Dashboard**: Live KPI cards (Total, Open, In Progress, Resolved, High-Priority tickets), category & priority charts, and recent tickets table.
2. **Create Support Ticket**: Validated submission form with auto-generated unique Ticket ID (`TKT-YYYYMMDD-XXXX`) and creation timestamp.
3. **Automatic Classification & Routing**:
   - `Technical` &rarr; `Technical Support` (`bug`, `error`, `crash`, `exception`, `application`, `software`)
   - `Billing` &rarr; `Finance Support` (`payment`, `refund`, `invoice`, `money`, `transaction`, `charge`)
   - `Account` &rarr; `Account Support` (`login`, `password`, `account`, `profile`, `registration`)
   - `Service` &rarr; `Customer Service` (`delivery`, `network`, `connection`, `service`, `internet`)
4. **Automatic Priority Calculation**:
   - `Critical`: `system down`, `complete outage`, `system crash`
   - `High`: `payment failure`, `cannot access`, `urgent`
   - `Medium`: `service issue`, `connection problem` (also used as default fallback)
   - `Low`: `general enquiry`, `information request`
5. **Ticket Management**: Search by keyword, filter by category/priority/status, update ticket status (`Open`, `In Progress`, `Resolved`), and delete tickets.
6. **Ticket Details**: Complete ticket view with agent resolution controls.
7. **Reports & Analytics**: Interactive Chart.js charts for Category, Priority, Resolved vs Unresolved tickets, and Department workload.

---

## Project Structure

```text
SmartSupportTicketSystem/
├── Jenkinsfile
├── pom.xml
├── sonar-project.properties
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/smartsupport/
    │   │   ├── SmartSupportApplication.java
    │   │   ├── config/
    │   │   │   └── WebConfig.java
    │   │   ├── controller/
    │   │   │   └── TicketController.java
    │   │   ├── dto/
    │   │   │   ├── TicketRequest.java
    │   │   │   ├── TicketStatsResponse.java
    │   │   │   └── TicketUpdateRequest.java
    │   │   ├── entity/
    │   │   │   └── Ticket.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InvalidTicketException.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   └── TicketRepository.java
    │   │   └── service/
    │   │       ├── PriorityService.java
    │   │       ├── TicketClassifier.java
    │   │       └── TicketService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── create-ticket.html
    │           ├── tickets.html
    │           ├── ticket-details.html
    │           ├── reports.html
    │           ├── css/style.css
    │           └── js/
    │               ├── api.js
    │               ├── dashboard.js
    │               ├── create-ticket.js
    │               ├── tickets.js
    │               ├── ticket-details.js
    │               └── reports.js
    └── test/
        ├── java/com/smartsupport/
        │   ├── controller/TicketControllerIntegrationTest.java
        │   └── service/
        │       ├── PriorityServiceTest.java
        │       ├── TicketClassifierTest.java
        │       └── TicketServiceTest.java
        └── resources/
            └── application.properties
```

---

## Installation Instructions

### Prerequisites
- **Java Development Kit (JDK) 17**
- **Apache Maven 3.8+**
- **Git**

### Clone the Repository
```bash
git clone <your-github-repository-url>
cd SmartSupportTicketSystem
```

---

## Application Execution Instructions

1. Build the project:
   ```bash
   mvn clean package
   ```
2. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
   Or execute the packaged JAR:
   ```bash
   java -jar target/smart-support-ticket-system.jar
   ```
3. Open the application in your browser:
   - **Dashboard**: `http://localhost:8080`
   - **H2 Database Console**: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:file:./data/smartsupportdb`
     - Username: `sa`
     - Password: *(leave blank)*

---

## Testing Instructions

Run all JUnit 5 and Mockito unit/integration tests and generate the JaCoCo coverage report:

```bash
mvn clean test
```

Test reports are generated under `target/surefire-reports/`, and the JaCoCo coverage report is generated at `target/site/jacoco/jacoco.xml`.

---

## API Documentation

Base URL: `/api/tickets`

| Method | Endpoint | Description | Request Body / Params | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/tickets` | Create & auto-classify a new ticket | JSON `{ customerName, customerEmail, subject, description }` | `201 Created` |
| `GET` | `/api/tickets` | List all tickets (optional filters) | Query: `category`, `priority`, `status`, `keyword` | `200 OK` |
| `GET` | `/api/tickets/{id}` | Retrieve a single ticket by numeric ID | Path: `id` | `200 OK` |
| `PUT` | `/api/tickets/{id}` | Update ticket status (`Open`, `In Progress`, `Resolved`) | JSON `{ status }` | `200 OK` |
| `DELETE` | `/api/tickets/{id}` | Delete a ticket by numeric ID | Path: `id` | `200 OK` |
| `GET` | `/api/tickets/search` | Search & filter tickets | Query: `keyword` (or `q`), `category`, `priority`, `status` | `200 OK` |
| `GET` | `/api/tickets/stats` | Get dashboard & analytics statistics | None | `200 OK` |

### Sample `POST /api/tickets` Request
```json
{
  "customerName": "Aarav Sharma",
  "customerEmail": "aarav@example.com",
  "subject": "Urgent payment failure on invoice",
  "description": "My card was charged twice and payment transaction failed."
}
```

---

## DevOps CI/CD Pipeline Setup (Jenkins, SonarQube, Artifactory)

1. **SonarQube**:
   - Configure a SonarQube server named `SonarQube` in Jenkins (*Manage Jenkins &rarr; System &rarr; SonarQube servers*).
   - Store the SonarQube authentication token as a Jenkins Secret Text credential.
   - Run standalone analysis if needed:
     ```bash
     mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_SONAR_TOKEN>
     ```
2. **JFrog Artifactory**:
   - Configure Maven `settings.xml` (managed in Jenkins via Config File Provider with ID `maven-artifactory-settings`) containing `<server>` entries for `artifactory-releases` and `artifactory-snapshots`.
   - Store your Artifactory base URL (e.g., `http://localhost:8082/artifactory`) as a Jenkins Secret Text credential with ID `artifactory-base-url`.
3. **Jenkins Pipeline**:
   - Create a Pipeline job in Jenkins pointing to the GitHub repository and `Jenkinsfile`.
   - Stages executed: Checkout &rarr; Install Dependencies &rarr; Compile &rarr; JUnit Tests &rarr; Publish Test Results &rarr; SonarQube Analysis &rarr; Quality Gate &rarr; Package JAR &rarr; Publish to JFrog Artifactory.

---

## Screenshots

Add screenshots of the running application for laboratory submission:

1. **Admin Dashboard** (`docs/screenshots/dashboard.png` — KPI cards, Category & Priority charts, Recent Tickets)
2. **Create Ticket Page** (`docs/screenshots/create-ticket.png` — Form submission & auto-classification result)
3. **All Tickets Page** (`docs/screenshots/all-tickets.png` — Search, filters, and status dropdowns)
4. **Ticket Details Page** (`docs/screenshots/ticket-details.png` — Ticket details and resolution update)
5. **Reports & Analytics Page** (`docs/screenshots/reports.png` — Chart.js analytics charts)
6. **Jenkins & SonarQube Pipeline** (`docs/screenshots/pipeline.png` — CI/CD execution & Quality Gate)
