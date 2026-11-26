# Decisions

The data model, module structure and endpoint list are in [ARCHITECTURE.md](ARCHITECTURE.md).
The API is browsable at http://localhost:8080/swagger-ui.html once the app runs.

## Choices I made

- **Kotlin with Spring Boot.** I chose the framework I know for this short project and spent the time on the Kotlin and on the rules of the domain. 
- **Contract first.** I wrote `openapi.yaml` before any code. The controller interfaces and the request
and response models are generated from it, so the code cannot drift from the contract. 
- **The user comes from an `X-User-Id` header.** The assignment says to assume the request tells who
the user is. The role is looked up in the database instead of being sent by the client, so nobody can
claim to be a teacher. With real login this becomes a token and no endpoint changes. 
- **H2 in memory.** Nothing to install: `./gradlew bootRun` starts with the schema and test data loaded. For this short project is the best idea as it's a service that runs locally.
- **A booking belongs to the child, not to the parent.** A child has one booking per conference, and every parent of that child sees it. The database enforces it with `unique (child_id, conference_id)`. That is why a booking stores the conference id next to the time slot id. 
- **Attending parents are stored separately.** The parent who books is added automatically. The other parent can add themselves. You can only add or remove yourself, a teacher can remove anyone. This is what lets the teacher's overview show which parent comes. Why? The parent who books is added automatically in this backend API only, if there's a UI the best idea is a popup asking if the parent will attend. 
- **One endpoint shows the evening to both roles.** A teacher sees every booking with child and parents. A parent sees only their own children's bookings, plus how many places are taken in every slot (`bookedConversations`, `available`). Parents can see what is free without seeing other families. So we ensure some privacy. 
- **A teacher acts as admin.** A teacher can book, move and cancel for any child, and remove time slots. 
- **Moving a booking changes its time slot.** It is not deleted and created again, so the booking keeps its id and its attending parents, and nothing is lost if the new slot turns out to be full. 
- **Deleting a conference or time slot that has bookings is rejected with 409.** I chose not to cancel a family's appointment silently. In a real product I would let the teacher confirm and then notify the parents, which is what the platform is for.
- **Time slots are generated from start time, end time and conversation length.** A last slot that does not fit completely is dropped. Capacity is stored per slot (`max_conversations`, default 1). 
- **Errors.** One sealed exception hierarchy (403, 404, 409) and a single handler that returns the `Error` body from the contract. Database constraints are the safety net and are returned as 409.
- **Three modules: person, conference, booking.** Each has its own domain classes, separate from the JPA entities, and other code reaches it through a facade. Conference and booking depend on each other: booking reads time slots to check capacity, conference reads bookings for the overview. I accepted that instead of adding events or a fourth module.

## What I left out, and why

- **Two parents booking the last place at the same moment.** Booking counts the bookings and then inserts, and nothing locks the time slot in between, so two simultaneous requests can both pass the check. The same child can never be booked twice, because of the unique constraint. To close the gap I would lock the time slot row inside the booking transaction (`SELECT ... FOR UPDATE`).
- **Conference ownership.** The table `T_CONFERENCE_TEACHERS` exists but nothing writes to it. Any teacher can delete any conference or time slot. Next step: store the creating teacher and check it.
- **Schools.** There is no school in the model. Every user sees every conference.
- **Updating a conference.** I built it and removed it. Changing the times or the conversation length of an evening that already has bookings needs rules and complexity that for now can be done with deleting the conference and creating it again.
- **Input validation in the contract.** `maxConversations` has no minimum, and a conversation length longer than the evening creates a conference without time slots.
- **Time zones.** Times are stored as local school time and returned with the server's offset.
- **Notifications** to parents when something changes.

## What goes wrong first at a hundred schools

1. **Everyone sees everything.** Without a school in the model, a parent gets the evenings of all hundred schools, and a teacher can remove another school's time slots. This breaks on day one. To fix this, we can add a school table, and group table and assign the teachers to the conferences. So every kid and teacher is assigned to a group, and every group is assigned to a school, like this we ensure privacy between schools. 
2. **Overbooked slots.** Bookings do not arrive spread out. The school sends the invitation and hundreds of parents book in the same minutes, going for the same popular slots. That is exactly when the unprotected last place gets booked twice.
3. **Lost data.** The database is in memory, so a restart loses every booking, and a second instance of the service would have its own separate data.

## How I used AI

I used Claude in three ways.

- **As a reviewer while designing.** I wrote the data model, the endpoint list, the OpenAPI contract and the code architecture myself and asked for a review of each version. It pointed out, for example, wrong unique constraints, missing error codes, and I reworked them.
- **As a coding agent.** After I had the facades and rules working, I used it to write the mappers, the tests and the test data. It also formatted this documentation. I read every change before committing it.
- **As a code reviewer.** To be able to review the whole code I asked the agent to review all, which gave me some comments that I manually changed.

## Time

The assignment asked for four hours. I spent around 1h, mostly on the whole architecture. The last 3h were coding, fixing bugs and testing.
