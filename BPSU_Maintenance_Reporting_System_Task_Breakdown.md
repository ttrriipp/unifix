# Implementation Task Breakdown: BPSU Maintenance Reporting System

**Source spec:** `BPSU_Maintenance_Reporting_System_Spec.md`  
**Updated:** June 29, 2026  
**Backend decision:** Laravel API + MySQL + Laravel Sanctum bearer tokens  
**SMS decision:** Log-first SMS templates before provider integration  
**Current status:** Tasks 1-29 completed; full physical-device QA pending

---

## Overview

This task breakdown is the standalone Phase 3 task plan for implementing the approved MVP. It follows dependency order and keeps work in verifiable slices:

1. Backend foundation and contracts first.
2. Android app shell and login next.
3. Request lifecycle features after authentication is stable.
4. Reports and SMS logging after core request flow exists.
5. Post-MVP Android UX navigation makes the working flows easier to use through dedicated screens.

The Android app remains the only user-facing MVP client. The Laravel backend provides API authentication, role checks, persistence, request workflow APIs, reports, and SMS logging.

---

## Applied Updates

### Completed

- [x] Task 1: Backend API/Auth Foundation  
  Commit: `787cdfa` - `Implement Laravel API auth foundation`  
  Verification: `php artisan test --compact --filter=ApiTokenFoundationTest`

- [x] Task 2: Backend Domain Schema and Seeds  
  Commit: `443df80` - `Add maintenance domain schema and seeds`  
  Verification: `php artisan test --compact --filter=DomainSchemaTest`

- [x] Task 3: Backend Login and Role Authorization  
  Commit: `90db696` - `Add API login and role authorization`  
  Verification: `php artisan test --compact --filter=ApiAuthenticationTest`

- [x] Task 4: Android App Shell and Dependencies
  Commit: `6e073b8` - `Add Android BPSU app shell`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

- [x] Task 5: Android Login Flow
  Commit: `0db34e7` - `Connect Android login to Laravel API`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

- [x] Task 6: Backend Master Data APIs
  Commit: `d5dcb97` - `Add backend master data APIs`
  Verification: `php artisan test --compact --filter=MasterDataApiTest`, `php artisan test --compact`

- [x] Task 7: Backend Request Submission API
  Commit: `5213117` - `Add backend request submission API`
  Verification: `php artisan test --compact --filter=RequestSubmissionApiTest`, `php artisan test --compact`

- [x] Task 8: Android PIC Request Submission and Tracking
  Commit: `4fbf338` - `Add Android PIC request submission`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

- [x] Task 9: Backend GESU Assessment and Queue
  Commit: `e0caf02` - `Add backend GESU assessment queue`
  Verification: `php artisan test --compact --filter=AssessmentQueueApiTest`, `php artisan test --compact`

- [x] Task 10: Android GESU Queue and Assessment Screens
  Commit: `b7b80ab` - `Add Android GESU assessment queue`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

- [x] Task 11: Backend Scheduling and Assignment
  Commit: `5163c75` - `Add backend scheduling assignment API`
  Verification: `php artisan test --compact --filter=SchedulingAssignmentApiTest`, `php artisan test --compact`

- [x] Task 12: Android Scheduling and Personnel Task List
  Commit: `45a0c84` - `Add Android scheduling and personnel tasks`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`, `php artisan test --compact`

- [x] Task 13: Backend Work Updates, Materials, and Completion
  Commit: `8942bc8` - `Add backend personnel work updates`
  Verification: `php artisan test --compact --filter=WorkUpdateApiTest`, `php artisan test --compact`

- [x] Task 14: Android Personnel Work Update Flow
  Commit: `0763aec` - `Add Android personnel work updates`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

- [x] Task 15: Backend Feedback and Reports
  Commit: `7a50cd0` - `Add backend feedback and reports`
  Verification: `php artisan test --compact --filter=FeedbackReportsApiTest`, `php artisan test --compact`

- [x] Task 16: Android Feedback and Reports Screens
  Commit: `24b7248` - `Add Android feedback and reports`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`, `php artisan test --compact`

- [x] Task 17: SMS Template and Failure Handling Pass
  Commit: `621ad06` - `Add SMS notification templates and failure handling`
  Verification: `php artisan test --compact --filter=SmsNotificationTest`, `php artisan test --compact`

- [x] Post-MVP Fix: Android report parsing without feedback
  Commit: `d4ed04b` - `Fix Android report parsing without feedback`
  Verification: `.\gradlew.bat :app:testDebugUnitTest`, `.\gradlew.bat :app:assembleDebug`

### Current Verification Baseline

- Backend full suite: `php artisan test --compact`
- Android unit tests: `.\gradlew.bat :app:testDebugUnitTest`
- Android debug build: `.\gradlew.bat :app:assembleDebug`
- Latest backend verified result: 39 tests passed, 189 assertions
- Latest Android parser/report fix verified with unit tests and debug build.

---

## Architecture Decisions

- Android uses Kotlin + Jetpack Compose.
- Backend uses Laravel 13 with versioned routes under `/api/v1`.
- Auth uses Laravel Sanctum bearer tokens for Android API requests.
- Roles are `admin`, `gesu`, `personnel`, and `pic`.
- GESU Staff and Foreman are represented by one `gesu` role for the MVP.
- Android display labels map backend role codes to `Requester`, `Maintenance Coordinator`, `Technician`, and `Admin`.
- Backend stores schedule as `scheduled_at` to keep date and time together.
- SMS is first implemented as durable `sms_logs` records and templates; sending provider integration comes later.
- Post-MVP Android UX work keeps the Laravel API contract stable and improves navigation in the app only.

---

## Task List

## Task 1: Backend API/Auth Foundation

**Status:** Completed
**Commit:** `787cdfa`

**Description:** Establish the Laravel API foundation, install Sanctum, register API routing, publish token storage, and prove bearer-token access works.

**Acceptance criteria:**
- [x] Laravel Sanctum is installed and configured.
- [x] Versioned API routing exists under `/api/v1`.
- [x] `GET /api/v1/health` returns a basic API health response.
- [x] `GET /api/v1/me` is protected by `auth:sanctum`.

**Verification:**
- [x] `php artisan test --compact --filter=ApiTokenFoundationTest`
- [x] `php artisan test --compact`

**Dependencies:** None  
**Estimated scope:** Completed

---

## Task 2: Backend Domain Schema and Seeds

**Status:** Completed  
**Commit:** `443df80`

**Description:** Add the MVP database schema and baseline seed records required by the request lifecycle.

**Acceptance criteria:**
- [x] Domain tables exist for roles, offices, categories, requests, status logs, work updates, materials, SMS logs, and feedback.
- [x] Users include employee ID, username, role, office, contact number, and status fields.
- [x] Seeder creates MVP roles, approved categories, starter offices, and sample accounts.

**Verification:**
- [x] `php artisan test --compact --filter=DomainSchemaTest`
- [x] `php artisan test --compact`

**Dependencies:** Task 1  
**Estimated scope:** Completed

---

## Task 3: Backend Login and Role Authorization

**Status:** Completed  
**Commit:** `90db696`

**Description:** Implement Android-facing login/logout, authenticated profile payloads, and role-based API middleware.

**Acceptance criteria:**
- [x] Active users can log in using username, employee ID, or email.
- [x] Login returns a Sanctum bearer token and role-aware user payload.
- [x] Inactive users cannot log in.
- [x] Logout revokes the current API token.
- [x] Role middleware allows required roles and rejects other roles.

**Verification:**
- [x] `php artisan test --compact --filter=ApiAuthenticationTest`
- [x] `php artisan test --compact`

**Dependencies:** Tasks 1-2  
**Estimated scope:** Completed

---

## Task 4: Android App Shell and Dependencies

**Status:** Completed

**Description:** Prepare the Android app for the BPSU maintenance MVP by replacing the default starter screen with a role-aware shell and API configuration surface.

**Acceptance criteria:**
- [x] App name/package-facing text reflects the BPSU maintenance system.
- [x] Compose app shell has login and role dashboard states.
- [x] API base URL is visible for local Laravel development.
- [x] Existing starter greeting is removed from the main experience.
- [x] UI references `bpsu-style-references` with the BPSU seal, red/white palette, and restrained gray panel treatment.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [x] Main activity now launches the BPSU maintenance login shell instead of the default greeting.

**Dependencies:** Tasks 1-3  
**Estimated scope:** Completed

---

## Task 5: Android Login Flow

**Status:** Completed; physical-device seeded-user login verified

**Description:** Connect the Android login screen to Laravel auth endpoints and route users to the correct role dashboard.

**Acceptance criteria:**
- [x] Login submits username/employee ID/email and password to `/api/v1/auth/login`.
- [x] Token and current user are stored for the in-memory app session.
- [x] Invalid login and inactive-account errors can be shown from API failures.
- [x] Successful users land on the role dashboard returned by Laravel.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [x] Manual login with seeded users from a physical Android device.

**Dependencies:** Task 4  
**Estimated scope:** Medium

---

## Task 6: Backend Master Data APIs

**Status:** Completed

**Commit:** `d5dcb97`

**Description:** Add API endpoints for offices, categories, and admin-managed user records.

**Acceptance criteria:**
- [x] Offices and categories can be listed by authenticated users.
- [x] Admin can create and update users, offices, and categories.
- [x] Admin can activate/deactivate users, offices, and categories.
- [x] Role middleware prevents non-admin master-data writes.

**Verification:**
- [x] `php artisan test --compact --filter=MasterDataApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Tasks 2-3  
**Estimated scope:** Completed

---

## Task 7: Backend Request Submission API

**Status:** Completed

**Commit:** `5213117`

**Description:** Allow PIC users to submit maintenance requests with required fields, optional photo path support, request number generation, status logging, and SMS log creation.

**Acceptance criteria:**
- [x] PIC can submit required request fields.
- [x] Backend generates `MR-{YYYY}-{0001}` style request numbers.
- [x] New request starts as `submitted`.
- [x] Initial status log is created.
- [x] SMS log entry is created for the request-submitted event.

**Verification:**
- [x] `php artisan test --compact --filter=RequestSubmissionApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Tasks 3 and 6  
**Estimated scope:** Completed

---

## Task 8: Android PIC Request Submission and Tracking

**Status:** Completed

**Commit:** `4fbf338`

**Description:** Build the PIC request submission form, PIC request list, and request detail/status tracking screens.

**Acceptance criteria:**
- [x] PIC can select category and office-linked location data.
- [x] Required fields are validated before submission.
- [x] Submitted requests appear in the PIC recent request list for the current app session.
- [x] Request tracking shows request number, status, location, room/area, and description after submission.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual PIC submit-and-view flow on physical device.

**Dependencies:** Tasks 5 and 7  
**Estimated scope:** Completed

---

## Task 9: Backend GESU Assessment and Queue

**Status:** Completed

**Commit:** `e0caf02`

**Description:** Add GESU endpoints for receiving, assessing, prioritizing, and queueing requests.

**Acceptance criteria:**
- [x] GESU can mark submitted requests as received.
- [x] GESU can set priority and assessment remarks.
- [x] Queue orders Emergency, High, Normal, Low, then earlier submitted first.
- [x] Status logs are recorded for receive and assessment actions.

**Verification:**
- [x] `php artisan test --compact --filter=AssessmentQueueApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Task 7  
**Estimated scope:** Completed

---

## Task 10: Android GESU Queue and Assessment Screens

**Status:** Completed

**Commit:** `b7b80ab`

**Description:** Build GESU screens for request queue, detail review, receive action, and assessment/priority update.

**Acceptance criteria:**
- [x] GESU sees all submitted and active requests.
- [x] Queue display follows backend priority/date ordering.
- [x] GESU can mark received and submit assessment details.
- [x] UI prevents PIC/personnel accounts from accessing GESU actions.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual GESU assessment flow on physical device.

**Dependencies:** Tasks 5 and 9  
**Estimated scope:** Completed

---

## Task 11: Backend Scheduling and Assignment

**Status:** Completed

**Commit:** `5163c75`

**Description:** Add GESU scheduling and personnel assignment endpoints.

**Acceptance criteria:**
- [x] GESU can set schedule and assigned maintenance personnel.
- [x] Request status changes to `scheduled`.
- [x] Assigned personnel can query their assigned tasks.
- [x] SMS logs are created for schedule notifications.

**Verification:**
- [x] `php artisan test --compact --filter=SchedulingAssignmentApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Task 9  
**Estimated scope:** Completed

---

## Task 12: Android Scheduling and Personnel Task List

**Status:** Completed

**Commit:** `45a0c84`

**Description:** Build GESU scheduling UI and maintenance personnel assigned-task list.

**Acceptance criteria:**
- [x] GESU can choose scheduled date/time and personnel.
- [x] Personnel users see only their assigned scheduled tasks.
- [x] Scheduled request details show assignment and schedule data.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual GESU-to-personnel assignment flow on physical device.

**Dependencies:** Tasks 10-11  
**Estimated scope:** Completed

---

## Task 13: Backend Work Updates, Materials, and Completion

**Status:** Completed

**Commit:** `8942bc8`

**Description:** Add personnel endpoints for starting work, recording action taken, recording materials used, and marking requests completed.

**Acceptance criteria:**
- [x] Assigned personnel can mark a request `in_progress`.
- [x] Assigned personnel can add work updates and materials used.
- [x] Action taken is required before marking completed.
- [x] Completed requests become available for PIC confirmation.

**Verification:**
- [x] `php artisan test --compact --filter=WorkUpdateApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Task 11  
**Estimated scope:** Completed

---

## Task 14: Android Personnel Work Update Flow

**Status:** Completed  
**Commit:** `0763aec`

**Description:** Build maintenance personnel screens for task progress, action taken, materials used, and completion.

**Acceptance criteria:**
- [x] Personnel can start assigned scheduled work.
- [x] Personnel can record action taken and remarks.
- [x] Personnel can add materials used.
- [x] Personnel can mark completed only after required action details exist.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual personnel work completion flow.

**Dependencies:** Tasks 12-13  
**Estimated scope:** Completed

---

## Task 15: Backend Feedback and Reports

**Status:** Completed  
**Commit:** `7a50cd0`

**Description:** Add PIC completion confirmation/reopen endpoints and filtered report endpoints for GESU/Admin.

**Acceptance criteria:**
- [x] PIC can confirm completed requests.
- [x] PIC can reopen unsatisfactory completed requests.
- [x] Feedback rating and remarks are saved.
- [x] GESU/Admin reports filter by date, office, category, status, priority, and personnel.

**Verification:**
- [x] `php artisan test --compact --filter=FeedbackReportsApiTest`
- [x] `php artisan test --compact`

**Dependencies:** Task 13  
**Estimated scope:** Completed

---

## Task 16: Android Feedback and Reports Screens

**Status:** Completed  
**Commit:** `24b7248`

**Description:** Build PIC feedback/confirmation screens and basic filtered reports for GESU/Admin.

**Acceptance criteria:**
- [x] PIC can confirm, rate, remark, or reopen completed work.
- [x] GESU/Admin can filter report data.
- [x] Report rows include request number, office, category, status, priority, dates, personnel, action taken, materials, and feedback when available.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual submit-to-report end-to-end flow.

**Dependencies:** Tasks 14-15  
**Estimated scope:** Completed

---

## Task 17: SMS Template and Failure Handling Pass

**Status:** Completed
**Commit:** `621ad06`

**Description:** Centralize SMS message templates and ensure all MVP notification events create durable logs without blocking request processing.

**Acceptance criteria:**
- [x] SMS templates exist for submitted, emergency, scheduled, in-progress, completed, and confirmed events.
- [x] SMS logs include recipient, message, event type, sending status, and timestamp.
- [x] Failed SMS sending or fake-driver failure does not roll back request workflow changes.
- [x] Provider-specific gateway integration remains isolated for future replacement.

**Verification:**
- [x] `php artisan test --compact --filter=SmsNotificationTest`
- [x] `php artisan test --compact`

**Dependencies:** Tasks 7, 11, 13, and 15  
**Estimated scope:** Completed

---

## Task 18: Android Navigation Foundation and Role Labels

**Status:** Completed
**Commit:** `9dadc00`

**Description:** Replace the one-page dashboard shell with a small in-app navigation model, shared app bar/header, role home entry points, and approved display labels while keeping backend role codes unchanged.

**Acceptance criteria:**
- [x] Backend role codes still use `pic`, `gesu`, `personnel`, and `admin`.
- [x] Android displays `Requester`, `Maintenance Coordinator`, `Technician`, and `Admin`.
- [x] Signed-in and preview users land on role home screens instead of a long stacked dashboard.
- [x] Users can navigate back from child screens to the role home.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual login/preview role navigation smoke test.

**Dependencies:** Tasks 4-17
**Estimated scope:** Completed

---

## Task 19: Requester Dedicated Screens

**Status:** Completed
**Commit:** `763e739`

**Description:** Split the Requester experience into dedicated screens for home, new request, my requests, request detail, and feedback/confirmation.

**Acceptance criteria:**
- [x] Requester can submit a new request from a dedicated New Request screen.
- [x] Requester can review own requests from a My Requests screen.
- [x] Requester can open a request detail screen and confirm or reopen completed work from a focused feedback screen.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual Requester submit, track, and feedback walkthrough on physical device.

**Dependencies:** Task 18
**Estimated scope:** Completed

---

## Task 20: Maintenance Coordinator Dedicated Screens

**Status:** Completed
**Commit:** `751a185`, `4e995c3`, `bf8e280`

**Description:** Split the Maintenance Coordinator experience into dedicated screens for queue review, request detail, assessment, scheduling/assignment, and reports.

**Acceptance criteria:**
- [x] Maintenance Coordinator can open a request queue screen and drill into request detail.
- [x] Receive, assessment, and scheduling actions happen on focused screens with clear primary actions.
- [x] Reports remain available from the Maintenance Coordinator home without crowding the queue workflow.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual Coordinator receive, assess, schedule, and report walkthrough on physical device.

**Dependencies:** Task 18
**Estimated scope:** Completed

---

## Task 21: Technician Dedicated Screens

**Status:** Completed
**Commit:** `751a185`, `8831f48`, `3329ab0`

**Description:** Split the Technician experience into dedicated screens for assigned tasks, task detail, work update, materials used, and completion.

**Acceptance criteria:**
- [x] Technician can view assigned tasks from a dedicated list screen.
- [x] Technician can open task detail before starting or updating work.
- [x] Work update, materials, and completion actions are presented as focused screens or steps.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual Technician start, update, materials, and complete walkthrough on physical device.

**Dependencies:** Task 18
**Estimated scope:** Completed

---

## Task 22: Admin Report Experience

**Status:** Completed
**Commit:** `a6e1550`, `af6b46f`, `ce7aaf6`, `6288a5c`

**Description:** Give Admin a dedicated report workflow with report home, filter controls, results list, and report detail view.

**Acceptance criteria:**
- [x] Admin lands on reports as the primary workflow screen.
- [x] Report filters use selectable chips for status/priority and date pickers for dates.
- [x] Admin can expand report details inline without losing filter context.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual Admin reports filter/results/detail walkthrough on physical device.

**Dependencies:** Task 18
**Estimated scope:** Completed

---

## Task 23: Post-MVP UX Polish and Manual QA

**Status:** Completed
**Commit:** `c812136`, `9396f59`, `ea1ff82`, plus UX polish commits

**Description:** Polish empty states, loading states, error messages, spacing, and physical-device QA for the dedicated-screen Android UX.

**Acceptance criteria:**
- [x] Empty states explain what the user can do next without exposing technical parser/API messages.
- [x] Loading and error states are consistent across Requester, Maintenance Coordinator, Technician, and Admin screens.
- [ ] Full physical-device workflow passes across all roles.

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [ ] Manual full workflow: Requester submit -> Coordinator assess/schedule -> Technician complete -> Requester confirm -> Admin/Coordinator reports.

**Dependencies:** Tasks 19-22
**Estimated scope:** Completed

---

## Task 24: Photo Attachment in Request Submission

**Status:** Completed
**Commit:** `c0a9420`

**Description:** Allow Requester to attach a photo from camera/gallery when submitting a maintenance request.

**Acceptance criteria:**
- [x] Android request form has an "Add Photo" button with image picker.
- [x] Selected photo shows as a thumbnail preview.
- [x] Backend accepts file upload and stores to `storage/app/public/requests/`.
- [x] Backend validates image type and max 2MB size.

**Verification:**
- [x] `php artisan test --compact` — 39 tests passed
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`

**Dependencies:** None
**Estimated scope:** Completed

---

## Task 25: Date Validation — No Past Dates

**Status:** Completed
**Commit:** `ea8986e`

**Description:** Prevent past dates from being selected or submitted in scheduling and preferred schedule fields.

**Acceptance criteria:**
- [x] Coordinator schedule date picker disallows dates before today.
- [x] Backend rejects `scheduled_at` in the past with 422.
- [x] Backend rejects `preferred_schedule` in the past with 422.

**Verification:**
- [x] `php artisan test --compact` — 39 tests passed
- [x] `.\gradlew.bat :app:assembleDebug`

**Dependencies:** None
**Estimated scope:** Completed

---

## Task 26: Personnel Specialization

**Status:** Completed
**Commit:** `c446e99`

**Description:** Add a specialization field to maintenance personnel (Electrician, Plumber, Carpenter) visible in scheduling and API responses.

**Acceptance criteria:**
- [x] Migration adds nullable `specialization` to `users`.
- [x] Seeder populates specialization for personnel accounts.
- [x] Personnel API response includes specialization.
- [x] Login/auth response includes specialization.
- [x] Schedule screen shows specialization on personnel chips.

**Verification:**
- [x] `php artisan test --compact` — 39 tests passed
- [x] `.\gradlew.bat :app:testDebugUnitTest`

**Dependencies:** None
**Estimated scope:** Completed

---

## Task 27: Department-Based Personnel Filtering

**Status:** Completed
**Commit:** `269fbe4`

**Description:** Filter scheduling personnel list by the request's office so only relevant technicians appear.

**Acceptance criteria:**
- [x] `personnel_offices` pivot table links personnel to offices they serve.
- [x] Seeder assigns personnel to specific offices.
- [x] `GET /api/v1/gesu/personnel?office_id=X` filters by office.
- [x] Android auto-passes the request's office_id when loading personnel for scheduling.

**Verification:**
- [x] `php artisan test --compact` — 39 tests passed
- [x] `.\gradlew.bat :app:testDebugUnitTest`

**Dependencies:** Task 26
**Estimated scope:** Completed

---

## Task 28: Admin User Management Screen (Android)

**Status:** Completed
**Commit:** `431fa8d`

**Description:** Add Android screens for Admin to list and view user accounts with search and role filtering.

**Acceptance criteria:**
- [x] Admin bottom nav adds a "Users" tab.
- [x] User list shows name, role badge, specialization badge, office, employee ID, status.
- [x] Admin can search users by name, username, or office.
- [x] Admin can filter by role (All/Admin/Coordinator/Technician/Requester).

**Verification:**
- [x] `.\gradlew.bat :app:testDebugUnitTest`
- [x] `.\gradlew.bat :app:assembleDebug`
- [x] `php artisan test --compact` — 39 tests passed

**Dependencies:** Task 26
**Estimated scope:** Completed

---

## Task 29: Admin Personnel per Department View

**Status:** Completed
**Commit:** `0c571d7`

**Description:** Admin can filter users by role to view personnel per department with specialization.

**Acceptance criteria:**
- [x] Role filter chips allow filtering to "Technician" role only.
- [x] Search by office name shows personnel assigned to specific departments.
- [x] Specialization badges visible on each personnel card.

**Verification:**
- [x] `.\gradlew.bat :app:assembleDebug`

**Dependencies:** Tasks 27, 28
**Estimated scope:** Completed

---

## Checkpoints

### Checkpoint 1: Backend Foundation

**Status:** Completed

- [x] Sanctum API auth works.
- [x] MVP domain schema exists.
- [x] Seeded roles and starter accounts exist.
- [x] Login/logout and role checks work.
- [x] Backend suite passes.

### Checkpoint 2: Android Login Foundation

**Status:** Completed

- [x] Android app builds.
- [x] Login screen replaces starter greeting.
- [x] Seeded users can log in from Android on a physical device.
- [x] Role dashboards are reachable after successful auth response or preview.

### Checkpoint 3: Request Submission and Assessment

**Status:** Implemented through Task 10; physical-device GESU assessment walkthrough pending

- [x] PIC can submit requests through the backend API.
- [x] PIC can track newly submitted requests in Android for the current app session.
- [x] GESU can assess and prioritize requests through the backend API.
- [x] GESU can review, receive, and assess requests through the Android UI.
- [x] Status logs are created for request workflow actions.

### Checkpoint 4: Scheduling and Completion

**Status:** Backend and Android personnel work update flow implemented through Task 14; PIC confirmation pending

- [x] GESU can schedule and assign personnel through the backend API and Android UI.
- [x] Personnel can view assigned scheduled tasks.
- [x] Personnel can update work and materials through the backend API and Android UI.
- [x] Requests can reach completed status through the backend API and Android UI.

### Checkpoint 5: MVP Completion

**Status:** SMS log slice implemented through Task 17; manual end-to-end MVP walkthrough pending

- [x] PIC can confirm or reopen completed requests through the backend API and Android UI.
- [x] Reports can be filtered by MVP criteria through the backend API and Android UI.
- [x] SMS logs are created for major events.
- [x] Backend verification commands pass for Task 17.

### Checkpoint 6: Post-MVP Android UX Navigation

**Status:** Completed through Task 23; physical-device full walkthrough pending

- [x] Role labels use Requester, Maintenance Coordinator, Technician, and Admin across Android UI.
- [x] Each role lands directly on their primary workflow screen (no intermediary Home).
- [x] Core workflows use dedicated screens instead of one long dashboard.
- [x] Requester workflow uses tabbed request list, FAB for new request, and drill-in detail/feedback screens.
- [x] Coordinator workflow uses scrollable-tab queue, drill-in assessment, and date/time picker scheduling.
- [x] Technician workflow uses accent-bar task cards, drill-in detail, and status-based work sections.
- [x] Admin/Coordinator reports use collapsible chip-based filters, date pickers, and expandable result rows.
- [x] All roles have a shared Account tab with profile info and sign-out with confirmation dialog.
- [x] Android unit tests and debug build pass after all UX tasks.
- [ ] Full physical-device role walkthrough passes.

---

## Parallelization Notes

- Safe to parallelize after Task 5: Android UI polish for role dashboards and backend master-data API tests.
- Must remain sequential: database migrations, request lifecycle status rules, and API contracts used by Android.
- Needs coordination: request/assessment/scheduling API response shapes before Android screens are wired to them.
- For Tasks 19-22, role-specific screen work can proceed independently only after Task 18 defines shared navigation, role labels, and app bar behavior.
- Task 23 must remain last because it verifies the whole dedicated-screen experience across roles.

---

## Open Questions

- What exact SMS gateway will be used after log-first SMS is complete?
- What evaluation instrument will be used: ISO 25010, customized survey, or both?
- Who will provide the official list of offices/colleges and personnel?

Resolved:
- App language: English.
- Android role display labels: `pic` -> Requester, `gesu` -> Maintenance Coordinator, `personnel` -> Technician, `admin` -> Admin.
