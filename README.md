# Parent-Teacher Conferences

A small backend that lets a teacher set up a parent-teacher conference evening and lets
parents book a time slot for their child. Built with Kotlin, Spring Boot, H2 and OpenAPI.

The choices I made are in [DECISIONS.md](DECISIONS.md).

## Requirements

- JDK 21 (any JDK 21+ works to launch Gradle; the build uses a Java 21 toolchain)
- Git, to clone the repository

Nothing else: Gradle is included through the wrapper and the database runs in memory.

### Setting up a new computer

**macOS**, with [Homebrew](https://brew.sh):

```bash
brew install --cask temurin@21
brew install git
```

**Windows**, in PowerShell, with `winget` (included in Windows 10 and 11):

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Git.Git
```

Open a new terminal afterwards, so it picks up the new programs, and check the Java version:

```bash
java -version
# openjdk version "21..."
```

## Start it

Get the code:

```bash
git clone https://github.com/eespunes/infowijs-code-assessment-eespunes
cd infowijs-code-assessment-eespunes
```

Start the app. The first run downloads Gradle and the dependencies, which takes a few minutes.

macOS and Linux:

```bash
./gradlew bootRun
```

Windows:

```powershell
.\gradlew.bat bootRun
```

The app starts on http://localhost:8080. It keeps running in that terminal; stop it with Ctrl+C.
Check that it's up by opening http://localhost:8080/actuator/health in a browser, or:

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP", ...}
```

The database is in memory and is rebuilt from `schema.sql` on every start, so each
restart begins from a clean state.

## Try it out

| What               | URL                                    |
|--------------------|----------------------------------------|
| Swagger UI         | http://localhost:8080/swagger-ui.html  |
| OpenAPI spec       | http://localhost:8080/openapi.yaml     |
| H2 database console| http://localhost:8080/h2-console       |

**Swagger UI** shows every endpoint. Open one, click *Try it out*, fill in the fields and
click *Execute* to send a real request.

**H2 console** lets you look at the data directly. Log in with:

- JDBC URL: `jdbc:h2:mem:conferences`
- User name: `sa`
- Password: *(empty)*

## Try it in five minutes

A walk through the main flow with the test data. Run the steps in order on a freshly started app
(the database is in memory, so a restart resets it). Use Swagger UI, or the `curl` lines below.

The `curl` lines are written for macOS, Linux and Git Bash. In Windows PowerShell the quoting of the
JSON bodies is different, so use Swagger UI there, or run them in Git Bash (installed with Git).

Who is who (also in `GET /v1/users`): 
- **Teachers:** 
  - **1** Anna
  - **2** Mark. 
- Parents: 
  - **3** Sophie and **4** Tom are the parents of Lotte (**7**) and Daan (**8**). 
  - **5** Fatima is the parent of Noah (**9**) and Sem (**10**). 
  - **6** Peter is the parent of Emma (**11**). 

Every request says who the user is with the `X-User-Id` header.

Evening **2** has four time slots, **12** to **15**, with two places each. Slot 12 is full.

**1. A parent looks at the evening.** Sophie sees how full every slot is (`bookedConversations`,
`available`), but no bookings, because none are for her children.

```bash
curl -H "X-User-Id: 3" localhost:8080/v1/conferences/2
```

**2. She books a slot for Lotte.** `201`. The booking gets id 100 and Sophie is added as attending parent.

```bash
curl -X POST -H "X-User-Id: 3" -H "Content-Type: application/json" \
  -d '{"timeSlotId":14,"childId":7}' localhost:8080/v1/timeslots/bookings
```

**3. She tries to book a second slot for Lotte.** `409`: a child has one booking per evening.

```bash
curl -X POST -H "X-User-Id: 3" -H "Content-Type: application/json" \
  -d '{"timeSlotId":15,"childId":7}' localhost:8080/v1/timeslots/bookings
```

**4. She moves the booking to another slot.** `200`. Same booking id, and Sophie is still attending.

```bash
curl -X PATCH -H "X-User-Id: 3" -H "Content-Type: application/json" \
  -d '{"timeSlotId":15}' localhost:8080/v1/timeslots/bookings/100
```

**5. The other parent joins.** `201`. Tom adds himself to Lotte's booking.

```bash
curl -X POST -H "X-User-Id: 4" -H "Content-Type: application/json" \
  -d '{"timeSlotBookingId":100}' localhost:8080/v1/timeslots/bookings/attend
```

**6. The teacher looks at the evening.** Anna sees every booking: which child comes when, and with
which parents. Lotte is in slot 15 with Sophie and Tom.

```bash
curl -H "X-User-Id: 1" localhost:8080/v1/conferences/2
```

**7. The teacher removes a free slot, for a break.** `204`. Slot 14 is empty again after step 4.

```bash
curl -X DELETE -H "X-User-Id: 1" localhost:8080/v1/timeslots/14
```

**8. The teacher tries to delete the evening.** `409`: it has bookings, and those are never
cancelled silently.

```bash
curl -X DELETE -H "X-User-Id: 1" localhost:8080/v1/conferences/2
```

## Generate the OpenAPI code

The API is spec-first: `src/main/resources/static/openapi.yaml` is the contract, and the
Kotlin API interfaces and models are generated from it with
[OpenAPI Generator](https://openapi-generator.tech) (`kotlin-spring`).

You normally don't need to do anything: the code is regenerated automatically before every
compile, so `./gradlew bootRun`, `./gradlew build` and `./gradlew test` always use the
latest spec.

To generate it on its own, for example after changing the spec:

```bash
./gradlew openApiGenerate
```

The output goes to `build/generated/openapi/` and is not committed:

- `com.infowijs.conferences.openapi.api`: one interface per tag (`ConferenceApi`,
  `TimeSlotApi`, ...) with the routes, headers and validation. Controllers implement these.
- `com.infowijs.conferences.openapi.model`: data classes for the request and response bodies.

Every route gets the base path from the `servers` URL in the spec (`/v1`). To serve the API
under another prefix without changing the spec, set `api.base-path` in `application.yml`.

If IntelliJ doesn't recognise the generated classes, run `./gradlew openApiGenerate` and
reload the Gradle project.

## Run the tests

```bash
./gradlew test
```

## Project layout

```
src/main/kotlin/com/infowijs/conferences/   application code
src/main/resources/application.yml          configuration (H2, Swagger UI)
src/main/resources/schema.sql               database schema
src/main/resources/static/openapi.yaml      API contract shown in Swagger UI
build/generated/openapi/                    Kotlin code generated from openapi.yaml
```
