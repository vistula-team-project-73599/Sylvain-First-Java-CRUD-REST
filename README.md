# First-Java-CRUD-REST

**Student ID: 74169**

A Java CRUD application for managing customers, built with **Spring Boot**, **Vaadin**, **Spring Data JPA** and an **H2** in-memory database, extended with a **REST API** that exchanges data in JSON.

This project extends my earlier *First Java CRUD* assignment (based on: https://github.com/vistula-team-project-74169/java-crud). The original Vaadin web interface still works, and the REST API and the GUI share the same data: a customer created through the API immediately shows up in the GUI, and the other way round.

---

## Features

- Vaadin web GUI at `/` (create, read, update, delete, filter by last name)
- REST API at `/api/customers` (CRUD and filtering by name)
- Info endpoint at `/api/info`
- Input validation (required names, valid email) with JSON error responses
- Customers now have an **email** field (in the GUI and in the API)
- Automated tests with MockMvc

Sample data (5 customers) is loaded at startup. Because H2 is an in-memory database, all changes are reset when the application restarts.

---

## Technologies

| Tool | Purpose |
|---|---|
| Java 21+ | Programming language |
| Spring Boot 4 | Application framework |
| Spring Web MVC | REST controllers and JSON |
| Jakarta Bean Validation | Validating request data |
| Vaadin | Web user interface written in Java |
| Spring Data JPA | Database access |
| H2 Database | In-memory database |
| JUnit 5 + MockMvc | Testing the REST API |
| Maven | Build tool and dependency management |

---

## Project structure

```
First-Java-CRUD-REST/
├── README.md
├── pom.xml
├── api-requests.http                  # Manual API tests (IntelliJ HTTP Client)
├── doc/                               # Screenshots
└── src/
    ├── main/java/com/example/crud_with_vaadin/
    │   ├── CrudWithVaadinApplication.java  # Main class, loads sample data
    │   ├── Customer.java                   # Entity (database table)
    │   ├── CustomerRepository.java         # Database access (Spring Data JPA)
    │   ├── CustomerEditor.java             # Vaadin form (create / update / delete)
    │   ├── MainView.java                   # Vaadin page with table and filter
    │   ├── CustomerRestController.java     # REST API: /api/customers
    │   ├── CustomerRequest.java            # Request body (DTO) with validation rules
    │   ├── CustomerNotFoundException.java  # Thrown when an id does not exist
    │   ├── ApiExceptionHandler.java        # Turns exceptions into JSON errors (400 / 404)
    │   ├── InfoController.java             # REST API: /api/info
    │   └── AppInfo.java                    # Response body of /api/info
    ├── main/resources/application.properties
    └── test/java/com/example/crud_with_vaadin/
        ├── CrudWithVaadinApplicationTests.java
        └── CustomerRestControllerTests.java # MockMvc tests for the REST API
```

---

## How to run

**Requirements:** Git and JDK 21 or newer.

```bash
git clone https://github.com/vistula-team-project-74169/First-Java-CRUD-REST.git
cd First-Java-CRUD-REST
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Then open:

| What | URL |
|---|---|
| Vaadin GUI | http://localhost:8080 |
| REST API | http://localhost:8080/api/customers |
| App info | http://localhost:8080/api/info |
| H2 database console | http://localhost:8080/h2-console (use the JDBC URL printed in the log at startup, user `sa`, empty password) |

In IntelliJ IDEA you can instead open `CrudWithVaadinApplication.java` and click the green ▶ next to the `main` method.

---

## REST API endpoints

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/customers` | Return all customers | 200 OK | |
| GET | `/api/customers?name=John` | Filter by first **or** last name (case-insensitive, partial match) | 200 OK | |
| GET | `/api/customers/{id}` | Return one customer | 200 OK | 404 Not Found, 400 if id is not a number |
| POST | `/api/customers` | Create a customer | 201 Created + `Location` header | 400 Bad Request (invalid data / invalid JSON) |
| PUT | `/api/customers/{id}` | Update a customer | 200 OK | 400 Bad Request, 404 Not Found |
| DELETE | `/api/customers/{id}` | Delete a customer | 204 No Content | 404 Not Found |
| GET | `/api/info` | Student ID, application name and version | 200 OK | |
| GET | `/api/customers/statistics` | Total number of customers (added by my partner, see below) | 200 OK | |

### Request body (POST and PUT)

```json
{
  "firstName": "Anna",
  "lastName": "Nowak",
  "email": "anna.nowak@example.com"
}
```

Validation rules: `firstName` and `lastName` must not be blank, `email` must not be blank and must be a valid email address.

### Customer response

```json
{ "id": 1, "firstName": "Jack", "lastName": "Bauer", "email": "jack.bauer@example.com" }
```

### Error responses

```json
{ "status": 404, "error": "Not Found", "message": "Customer with id 999 not found" }
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "firstName": "First name is required",
    "email": "Email must be a valid email address"
  }
}
```

### /api/info response

```json
{ "studentId": "74169", "applicationName": "First-Java-CRUD-REST", "version": "1.0.0" }
```

The values are configured in `src/main/resources/application.properties` (`app.student-id`, `app.name`, `app.version`).

---

## Example API requests

The file [`api-requests.http`](api-requests.http) contains one request per endpoint. In IntelliJ IDEA open it and click the green ▶ next to a request.

With curl (Git Bash, Linux, macOS):

```bash
# Get all customers
curl http://localhost:8080/api/customers

# Get one customer
curl http://localhost:8080/api/customers/1

# Customer that does not exist -> 404
curl -i http://localhost:8080/api/customers/999

# Create a customer -> 201
curl -i -X POST http://localhost:8080/api/customers \
     -H "Content-Type: application/json" \
     -d '{"firstName":"Anna","lastName":"Nowak","email":"anna.nowak@example.com"}'

# Invalid data -> 400
curl -i -X POST http://localhost:8080/api/customers \
     -H "Content-Type: application/json" \
     -d '{"firstName":"","lastName":"Nowak","email":"not-an-email"}'

# Update a customer -> 200
curl -i -X PUT http://localhost:8080/api/customers/1 \
     -H "Content-Type: application/json" \
     -d '{"firstName":"Jack","lastName":"Bauer","email":"jack.bauer@ctu.gov"}'

# Delete a customer -> 204
curl -i -X DELETE http://localhost:8080/api/customers/5

# Filter by name
curl "http://localhost:8080/api/customers?name=bauer"

# Application info
curl http://localhost:8080/api/info
```

> **Windows PowerShell:** `curl` is an alias for `Invoke-WebRequest` there. Use `curl.exe` instead, and escape the quotes inside JSON, for example:
> ```powershell
> curl.exe -i -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d '{\"firstName\":\"Anna\",\"lastName\":\"Nowak\",\"email\":\"anna.nowak@example.com\"}'
> ```
> Or simply use Git Bash or the `api-requests.http` file.

---

## Running the tests

```bash
./mvnw test          # Windows: mvnw.cmd test
```

`CustomerRestControllerTests` uses **MockMvc** to send simulated HTTP requests to the API (no real server needed). It covers: list all, get by id (200 and 404), create (201 and 400), update (200 and 404), delete (204), filter by name and `/api/info`. Each test runs in a transaction that is rolled back, so tests do not affect each other.

---

## Screenshots

All screenshots are stored in the [`doc`](doc) folder.

| | |
|---|---|
| Application running locally | ![App running](doc/01-app-running.png) |
| GET all customers | ![GET all](doc/02-get-all.png) |
| POST create customer (201) | ![POST](doc/03-post.png) |
| PUT update customer (200) | ![PUT](doc/04-put.png) |
| DELETE customer (204) | ![DELETE](doc/05-delete.png) |
| Filter by name | ![Filter](doc/06-filter.png) |
| Error response (404) | ![404](doc/07-error-404.png) |
| Statistics endpoint | ![Statistics](doc/08-statistics.png) |

The older screenshots `doc/img*.png` come from the previous *First Java CRUD* assignment.

---

## Pull Requests

- My partner's Pull Request in this repository (adds `/api/customers/statistics`): **TODO: add link**
- My Pull Request in my partner's repository: **TODO: add link**

## Partner contribution

The endpoint `GET /api/customers/statistics` was implemented by my partner through a Pull Request, which I reviewed and merged. It returns the total number of customers (calculated from the database, not hardcoded) and the contributor's student ID:

```json
{ "totalCustomers": 5, "contributorStudentId": "TODO" }
```

---

## Troubleshooting

Problems encountered while setting up this project, and how they were fixed.

### `fatal: not in a git directory`
Occurs when running `git config user.email ...` without `--global` outside a repository. Fix: add `--global`.

### Maven sync fails with `Unable to create injector` / `No implementation for ArtifactHandlerManager was bound`
The Maven wrapper downloaded Maven 4, which this IntelliJ version cannot import. Fix: pin the wrapper to Maven 3.9.

1. Open `.mvn/wrapper/maven-wrapper.properties`.
2. Set:
```
   distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.12/apache-maven-3.9.12-bin.zip
```
3. In the **Maven** tool window, click **Reload All Maven Projects**.

It also helps to set **Settings → Build, Execution, Deployment → Build Tools → Maven → Maven home path** to **Bundled (Maven 3)**. Updating IntelliJ to a newer version also solves it.

### `release version 5 not supported` / `SDK does not support source version 1.5`
A symptom of the failed Maven sync: IntelliJ did not read `pom.xml` and fell back to Java 1.5. Fix the Maven sync first. Do **not** downgrade the SDK.

### `Cannot run program ".../openjdk-27/bin/java"`
IntelliJ was pointing to a JDK that was not fully installed. Fix:

1. **File → Project Structure → Project → SDK → Download JDK** and choose a stable version (21 recommended).
2. Set the same JDK under **Modules → Dependencies → Module SDK**.
3. Remove broken JDK entries under **Platform Settings → SDKs**.
4. Set the same JDK for **Maven → Importing → JDK for importer** and **Maven → Runner → JRE**.
5. Reload Maven and **Build → Rebuild Project**.

### `curl` in PowerShell shows strange output or errors
In Windows PowerShell `curl` is an alias for `Invoke-WebRequest`. Use `curl.exe`, Git Bash, or the `api-requests.http` file.

### Port 8080 already in use
Another application (or an older run of this one) is still running. Stop it, or start this app on another port: `mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

### Wrong icon in the browser tab
Chrome caches tab icons per address. If another project ran on `localhost:8080` before, its icon may still appear. Open the page in an Incognito window or clear cached images to fix it.

---

## Author

- Student ID: 74169
- GitHub: [User74169](https://github.com/User74169)
