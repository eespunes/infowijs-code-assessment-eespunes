# Architecture

Reference material for [DECISIONS.md](DECISIONS.md): the data model and how the code is organized.

## Data model

```mermaid
erDiagram
    T_PERSON_TYPES ||--o{ T_PERSONS : "classifies"
    T_PERSONS ||--o| T_USERS : "has account"
    T_PERSONS ||--o{ T_PARENT_CHILD : "is parent in"
    T_PERSONS ||--o{ T_PARENT_CHILD : "is child in"
    T_CONFERENCES ||--o{ T_CONFERENCE_TEACHERS : "run by"
    T_PERSONS ||--o{ T_CONFERENCE_TEACHERS : "runs"
    T_CONFERENCES ||--o{ T_TIME_SLOTS : "has"
    T_TIME_SLOTS ||--o{ T_TIME_SLOTS_BOOKINGS : "booked in"
    T_PERSONS ||--o{ T_TIME_SLOTS_BOOKINGS : "child attends"
    T_TIME_SLOTS_BOOKINGS ||--o{ T_TIME_SLOTS_BOOKING_ATTENDANTS : "accompanied by"
    T_PERSONS ||--o{ T_TIME_SLOTS_BOOKING_ATTENDANTS : "parent attends"
    T_CONFERENCES ||--o{ T_TIME_SLOTS_BOOKINGS : "contains"

    T_PERSON_TYPES {
        id id PK
        string role
    }
    T_PERSONS {
        id id PK
        string first_name
        string last_name
        id person_type_id FK
    }
    T_USERS {
        id id PK
        string email UK
        id person_id FK,UK
    }
    T_PARENT_CHILD {
        id parent_id PK,FK
        id child_id PK,FK
    }
    T_CONFERENCES {
        id id PK
        date conference_date
        time start_time
        time end_time
    }
    T_CONFERENCE_TEACHERS {
        id id PK
        id conference_id FK
        id teacher_id FK
    }
    T_TIME_SLOTS {
        id id PK
        id conference_id FK
        datetime starts_at
        int duration_minutes
        int max_conversations "default 1"
    }
    T_TIME_SLOTS_BOOKINGS {
        id id PK
        id time_slot_id FK
        id conference_id FK
        id child_id FK
    }
    T_TIME_SLOTS_BOOKING_ATTENDANTS {
        id id PK
        id time_slot_booking_id FK
        id parent_id FK
    }
```

### Constraints

- `T_PARENT_CHILD`: primary key (parent_id, child_id)
- `T_CONFERENCE_TEACHERS`: unique (conference_id, teacher_id)
- `T_TIME_SLOTS_BOOKINGS`: unique (child_id, conference_id)
- `T_TIME_SLOTS_BOOKING_ATTENDANTS`: unique (parent_id, time_slot_booking_id)

`T_CONFERENCE_TEACHERS` exists in the schema but nothing writes to it yet (see "Left out" in DECISIONS.md).

## Modules

| Module | Responsibility |
|---|---|
| `person` | People, their type (teacher, parent or child), users and parent-child relations. Read-only reference data |
| `conference` | Conference evenings and their time slots |
| `booking` | Bookings of a time slot for a child, and the parents attending |

`conference` and `booking` both use `person`. They also use each other: `booking` reads time slots to
check capacity, and `conference` reads bookings to build the evening overview.

## Layers inside a module

| Package | Contains |
|---|---|
| `domain` | Immutable data classes. No framework or persistence annotations |
| `facade` | The module's interface. Controllers and other modules call this |
| `application` | The facade implementation: rules, permissions and transactions |
| `rest` | Controllers implementing the interfaces generated from `openapi.yaml` |
| `persistence` | Spring Data repositories |
| `entity` | JPA entities |
| `mapper` | Extension functions: entity to domain, domain to API model |

Outside the modules: `exception` (the API exceptions and the single exception handler) and
`config` (Swagger UI).

## Structure

```
person/
  domain/        Person, PersonType, User
  facade/        PersonFacade
  application/   PersonFacadeImpl
  rest/          UserController
  persistence/   PersonRepository, UserRepository
  entity/        PersonEntity, PersonTypeEntity, UserEntity, ParentChildEntity
  mapper/        PersonMapper, UserMapper

conference/
  domain/        Conference, TimeSlot
  facade/        ConferenceFacade, TimeSlotFacade
  application/   ConferenceFacadeImpl, TimeSlotFacadeImpl
  rest/          ConferenceController, TimeSlotController
  persistence/   ConferenceRepository, TimeSlotRepository
  entity/        ConferenceEntity, TimeSlotEntity, ConferenceTeacherEntity
  mapper/        ConferenceMapper, TimeSlotMapper

booking/
  domain/        TimeSlotBooking, TimeSlotBookingAttendant
  facade/        TimeSlotBookingFacade, TimeSlotBookingAttendantFacade
  application/   TimeSlotBookingFacadeImpl, TimeSlotBookingAttendantFacadeImpl
  rest/          TimeSlotBookingController, TimeSlotBookingAttendantController
  persistence/   TimeSlotBookingRepository, TimeSlotBookingAttendantRepository
  entity/        TimeSlotBookingEntity, TimeSlotBookingAttendantEntity
  mapper/        TimeSlotBookingMapper, TimeSlotBookingAttendantMapper
```

## API

The contract is `src/main/resources/static/openapi.yaml`. With the app running it is browsable at
http://localhost:8080/swagger-ui.html. All paths start with `/v1`.

| Method and path | Who | What |
|---|---|---|
| `GET /users` | anyone | Lists the test users, to find ids to try the API with |
| `GET /conferences` | teacher, parent | All evenings with their time slots |
| `POST /conferences` | teacher | Creates an evening and generates its time slots |
| `GET /conferences/{id}` | teacher, parent | One evening. Teachers see every booking, parents only their own children's |
| `DELETE /conferences/{id}` | teacher | Removes an evening without bookings |
| `DELETE /timeslots/{id}` | teacher | Removes a time slot without bookings, for example for a break |
| `POST /timeslots/bookings` | parent, teacher | Books a time slot for a child |
| `PATCH /timeslots/bookings/{id}` | parent, teacher | Moves a booking to another time slot |
| `DELETE /timeslots/bookings/{id}` | parent, teacher | Cancels a booking |
| `POST /timeslots/bookings/attend` | parent | Adds yourself as attending parent |
| `DELETE /timeslots/bookings/attend/{id}` | parent, teacher | Removes an attending parent |
