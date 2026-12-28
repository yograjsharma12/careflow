# CareFlow

Shows a patient's care events on one timeline, finds what was missed, and gives a coordinator a task to fix it.
All patients are made up.

## Status

All 6 phases are built. Gaps are found and closed automatically, on screen, with a login.
The AI brief is written by a mock provider, not a real AI model yet.
Every service accepts connections from your own computer only.

| Service | Port | Job |
|---|---|---|
| `discovery-server` | 8761 | Eureka: knows where each service is running |
| `api-gateway` | 8080 | The single entry point |
| `auth-service` | 8081 | Login. The only service that can create a token |
| `care-core` | 8082 | Patients, timeline, gaps and tasks |
| `rules-service` | 8083 | Finds missed care, every day or on request |
| `ai-service` | 8084 | Writes the brief. Not reachable from the browser |
| `web` | 5173 | The React screens |

## You need

JDK 17 or newer, Maven 3.6.3 or newer, MySQL 8.0.16 or newer, and Node 20.19+ or 22.12+.

## Set up the databases (once)

```
mysql -u root -p < db/init.sql
```

Windows PowerShell does not support `<`. Use Command Prompt, or open the file in MySQL Workbench and run it.

## Run

Open six terminals in this folder and start them in this order:

```
mvn -pl discovery-server spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl care-core spring-boot:run
mvn -pl rules-service spring-boot:run
mvn -pl ai-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Open http://localhost:8761 to see all five services listed.

If the gateway answers 503, wait up to 30 seconds. It has not found the service in Eureka yet.

## Run the screens

Open the `web` folder in VS Code and use a Command Prompt terminal:

```
npm install
npm run dev
```

Then open http://localhost:5173. Use exactly this address, because the gateway accepts browser calls from it only.

## Demo logins

| Email | Role | Password |
|---|---|---|
| `anita@careflow.demo` | Coordinator | `Demo@123` |
| `ravi@careflow.demo` | Patient 1 | `Demo@123` |
| `meera@careflow.demo` | Patient 2 | `Demo@123` |

## Try the whole loop without the screens

Run `db/reset-demo.sql` in MySQL Workbench. Then, in PowerShell:

```
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json" -Body '{"email":"anita@careflow.demo","password":"Demo@123"}'
$anita = @{ Authorization = "Bearer " + $login.token }

Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/rules/run -Headers $anita
Invoke-RestMethod -Uri http://localhost:8080/api/patients -Headers $anita
Invoke-RestMethod -Method Patch -Uri http://localhost:8080/api/events/2 -Headers $anita -ContentType "application/json" -Body '{"status":"BOOKED"}'
```

The rules find 4 gaps: 3 for Ravi, 1 for Kabir and none for Meera. Booking the referral closes one of Ravi's.

## Test

```
mvn test
```

The tests use an in-memory database, so MySQL does not need to be running.

## Start again with clean data

Stop `care-core`, run this, then start `care-core` again:

```
mysql -u root -p < db/reset-core.sql
```

## Deploy with Docker

This runs everything on one computer or cloud server. It needs Docker and about 4 GB of memory.

1. Copy `.env.example` to `.env` and fill in every value.
2. Run `docker compose up -d --build`. The first time takes several minutes.
3. Open http://localhost and log in with a demo email and your `DEMO_PASSWORD`.

On a server, put your domain in `SITE_ADDRESS` and open ports 80 and 443. HTTPS is then set up automatically.
Never put it online without a domain and HTTPS, and never load real patient data.

Stop it with `docker compose down`. Add `-v` to delete the data too, so the demo starts clean.

**Not built yet:** encrypted calls between the services, an audit log, and Kafka.

## API overview

All calls go through http://localhost:8080 and need `Authorization: Bearer <token>`, except login.

| Call | Who | What it does |
|---|---|---|
| `POST /api/auth/login` | Everyone | Log in and get a token |
| `GET /api/patients` | Coordinator | Patients with their number of open gaps |
| `GET /api/patients/{id}` | Coordinator | One patient's details |
| `GET /api/patients/{id}/timeline` | Coordinator, or that patient | Events in date order |
| `GET /api/patients/{id}/gaps` | Coordinator | Open and closed gaps |
| `POST /api/patients/{id}/events` | Coordinator | Add an event. May close a gap |
| `POST /api/patients/{id}/brief` | Coordinator | Generate the AI brief |
| `PATCH /api/events/{id}` | Coordinator | Change an event's status. May close a gap |
| `POST /api/gaps/{id}/close` | Coordinator | Close a gap with a reason |
| `GET /api/tasks` | Coordinator | Open tasks, unassigned first |
| `PATCH /api/tasks/{id}/assign` | Coordinator | Take a task |
| `POST /api/rules/run` | Coordinator | Check for missed care now |
| `GET /api/me/journey` | Patient | Own timeline |

Errors: 400 wrong input, 401 not logged in, 403 not allowed, 404 not found, 409 does not fit the current state, 429 too many wrong passwords, 502 brief rejected, 503 a service is not available.

## Test cases from the capstone brief

| ID | Scenario | Proved by |
|---|---|---|
| TC01 | Retrieve patient profile | `PatientApiTest.retrievesPatientProfile` |
| TC02 | Miss appointment | `RuleEngineTest.raviHasThreeProblems`, `aBookedVisitIsMissedOnceItsDateHasPassed` |
| TC03 | Leave referral incomplete | `RuleEngineTest.aReferralIsLateOnlyAfterTheLimit` |
| TC04 | Trigger administrative follow-up | `InternalApiTest.aReportCreatesOneGapAndOneTaskEvenIfSentTwice` |
| TC05 | Generate journey summary | `BriefTest.aBriefWithRealSourcesIsShownWithItsLabel`, `aMadeUpSourceIsRejected` |
| TC06 | Assign follow-up | `AccessTest.aTaskIsAssignedToTheLoggedInCoordinator` |
| TC07 | Complete task | `CareLoopTest.bookingTheReferralClosesItsGapAndTask` |
| TC08 | Unauthorized patient access | `AccessTest.aPatientCannotSeeAnotherPatient` |

A task has no "complete" button. It is completed when the real event is fixed, or when the gap is closed with a reason.
