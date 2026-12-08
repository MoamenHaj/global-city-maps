Global City Maps (GCM)
A Java-based client–server desktop application for managing city maps, points of interest, guided tours, customer records, and related service workflows.

Developed as an academic software engineering project at the University of Haifa, GCM demonstrates object-oriented design, layered application architecture, network communication, and relational database integration.
Features
Area	Functionality
City catalog	Browse and search cities, maps, points of interest (POIs), and tours.
Content management	Create and update city records, POIs, and tour information.
Account management	User registration, login, and customer and employee records.
Approval workflows	Submit, review, approve, or reject content modification requests.
Purchases	Manage tour purchases, access records, and purchase history.
Customer support	Create support requests, respond to tickets, and display notifications.
Reporting	Generate daily statistics and periodical reports; record user activity.


Technology Stack
Layer	Technologies
Language	Java 17
Desktop UI	JavaFX 17, FXML
Network communication	OCSF (Object Client-Server Framework), Java sockets, typed messages and DTOs
Persistence	Hibernate ORM 6.5, Jakarta Persistence (JPA), MySQL, JDBC
Data serialization	Gson, Java serialization
Build and packaging	Apache Maven, JavaFX Maven Plugin, Maven Shade Plugin


Architecture
GCM separates presentation, network communication, business logic, and persistence. Client requests are represented by shared message types and data transfer objects (DTOs). The server dispatches requests to dedicated handlers, which coordinate application services and database operations.
```mermaid
flowchart TD
    A[JavaFX Desktop Client] --> B[UI Controllers and Client Session]
    B --> C[GcmClient / OCSF]
    C <-->|TCP messages and DTOs| D[GcmServer / OCSF]
    D --> E[Request Handlers]
    E --> F[Business Services]
    E --> G[Repository and Persistence]
    F --> G
    G --> H[(MySQL Database)]
```
Engineering Design
- Separation of concerns: UI controllers, network handlers, services, and persistence components are organized into dedicated packages.
- Message-based communication: Shared message types and DTOs define client–server requests and responses.
- Relational persistence: Hibernate and JPA map domain entities to MySQL tables.
- Transaction management: A reusable repository transaction method handles commit, rollback, and session cleanup.
- Separate application packaging: Maven profiles define standalone client and server JAR builds.
Repository Structure
global-city-maps/
├── GCM_Project/
│   ├── pom.xml
│   └── src/main/
│       ├── java/org/gcm/
│       │   ├── client/
│       │   │   ├── App/            # Desktop application entry points
│       │   │   ├── net/            # Client network communication
│       │   │   ├── session/        # Client session state
│       │   │   └── ui/             # JavaFX controllers and views
│       │   ├── common/
│       │   │   ├── dto/            # Shared data transfer objects
│       │   │   ├── enums/          # Message types
│       │   │   ├── ocsf/           # Client-server framework
│       │   │   └── serialization/ # Serialization utilities
│       │   └── server/
│       │       ├── App/            # Server entry point
│       │       ├── entity/         # JPA domain entities
│       │       ├── net/            # Server and request handlers
│       │       ├── repo/           # Database access and transactions
│       │       └── service/        # Application business logic
│       └── resources/              # FXML views and Hibernate configuration
├── gcmsdump.sql                     # Database initialization dump
└── README.md
Getting Started
Prerequisites
- JDK 17
- Apache Maven
- MySQL Server 8.x
- Git
- A desktop environment supporting JavaFX
The current Maven configuration includes a Windows-specific JavaFX graphics dependency. For macOS or Linux, adjust the platform classifier in GCM_Project/pom.xml to match your environment before running the client.
1. Clone the repository
git clone https://github.com/MoamenHaj/global-city-maps.git
cd global-city-maps
2. Initialize the database
Start MySQL locally. Inspect gcmsdump.sql before importing it, and use a sanitized development copy containing only data you are authorized to use. The dump creates and selects the gcm database. On a local development database, import the reviewed SQL file using the MySQL client (replace YOUR_DB_USER with your local MySQL username):
mysql -u YOUR_DB_USER -p < gcmsdump.sql
In MySQL Workbench, you can instead open the reviewed SQL file and execute it against your local server.

Edit the following configuration file locally:
GCM_Project/src/main/resources/hibernate.properties
Set the database connection values for your development environment:
hibernate.connection.driver_class=com.mysql.cj.jdbc.Driver
hibernate.connection.url=jdbc:mysql://localhost:3306/gcm?serverTimezone=UTC
hibernate.connection.username=YOUR_DB_USER
hibernate.connection.password=YOUR_DB_PASSWORD
Keep the remaining Hibernate settings appropriate for local development. Never commit real passwords, personal customer records, or other sensitive information. The current application loads Hibernate configuration from its resources, so do not distribute locally built JARs containing real credentials.
3. Build and start the server
From the repository root:
cd GCM_Project
mvn clean package -Pserver
java -jar target/gcm-server.jar
The server is configured to listen on port 5555. Leave it running while starting the client.
4. Start the JavaFX client
Open a second terminal in the GCM_Project directory:
mvn javafx:run
The client connects to localhost:5555 by default and loads the city catalog.

Alternatively, package the client with its dedicated Maven profile:
mvn package -Pclient
java -jar target/gcm-client.jar
These commands follow the project's Maven profiles and entry-point configuration. A clean build and complete setup have not been independently verified; platform-specific adjustments may be necessary.
Validation and Testing
The repository includes org.gcm.client.ClientTest, a console-based client smoke-check utility that connects to the local server, requests the catalog, and prints the returned city records. With the server running, execute this class from a Java IDE configured for the Maven project.

Suggested manual checks for a local development environment:
- Verify server startup and client connectivity.
- Browse the city catalog and retrieve tour and POI information.
- Verify registration and login using authorized test accounts.
- Exercise content modification and approval workflows.
- Verify purchase records, support requests, and report generation.
The current repository does not demonstrate a dedicated automated JUnit test suite or CI workflow.
Project Status
This repository contains an academic desktop application, not a production-hosted service. It is intended to demonstrate software engineering and database-backed client–server application development.

Potential next improvements include automated unit and integration tests, CI builds, externalized database configuration, sanitized seed data, and stronger authentication and authorization controls.
Author
Moamen Haj Yousef — Computer Science student, University of Haifa
