# Spec: Android-Based Maintenance Reporting System with SMS Notifications for BPSU Main Campus

**Status:** Approved MVP scope  
**Version:** 1.0  
**Scope Decision:** Android only, BPSU Main Campus only, limited-time development  
**Prepared for:** Bataan Peninsula State University – Main Campus  
**System Type:** Mobile-based maintenance request, scheduling, tracking, notification, and reporting system

---

## 1. Approved Assumptions and Decisions

1. The system will be developed for **Bataan Peninsula State University – Main Campus only**.
2. The first version will be **Android only**. No web dashboard will be included in the MVP.
3. The system will be developed within **limited time**, so the scope will focus on essential maintenance reporting and monitoring features.
4. Ordinary employees may report issues internally to their immediate superior or office person-in-charge, but only the **authorized Person-in-Charge (PIC) / Office Representative** will submit the official maintenance request using the Android app.
5. The app will have role-based screens for:
   - Requester (`pic`)
   - Maintenance Coordinator (`gesu`)
   - Technician (`personnel`)
   - Admin (`admin`)
6. GESU Staff and Foreman may be combined into one role during development to reduce complexity.
7. The system will not include offline sync, web dashboard, full procurement, QR/barcode inventory, or multi-campus deployment in the MVP.
8. Photos will be optional, not required.
9. Inventory will be limited to simple recording of materials used, not full asset or procurement management.
10. SMS notifications will be limited to important request events only.

---

## 2. Objective

The objective of this project is to design, develop, and evaluate an **Android-Based Maintenance Reporting System with SMS Notifications** for BPSU Main Campus.

The system will improve the maintenance request process by allowing authorized office representatives to submit maintenance requests, enabling GESU staff or the foreman to assess and prioritize concerns, supporting scheduling and assignment of maintenance personnel, notifying users through SMS, recording actions and materials used, collecting completion confirmation/feedback, and generating basic reports.

The system supports the existing BPSU maintenance and utility service procedures by digitizing essential steps such as request submission, assessment, scheduling, service execution, completion confirmation, documentation, and feedback.

---

## 3. Background and Rationale

The current maintenance process relies on request forms, manual assessment, staff coordination, scheduling, and documentation. Existing BPSU reference documents show that maintenance and utility services involve receiving a request, reviewing details, assessing the need, forwarding for approval when needed, conducting inspection and assessment based on availability and urgency, executing the task, and asking the client to confirm completion and provide feedback.

The BPSU Building and Facilities Repair and Maintenance Plan also emphasizes the need to address urgent concerns, conduct initial assessment, prioritize and dispatch personnel, perform correction and repair, verify results, document the incident, record actions and materials used, and conduct follow-up when necessary.

Because these steps involve multiple people and status changes, the proposed Android system will provide a centralized way to track requests, improve communication, support prioritization, record work performed, and produce reports for accountability and future planning.

---

## 4. Scope

### 4.1 In Scope

The MVP will include:

1. User login and role-based access
2. Office/college registration
3. Maintenance category management
4. Maintenance request submission
5. Optional photo attachment
6. Request list and request details
7. Initial assessment and priority assignment
8. Request queuing
9. Scheduling and personnel assignment
10. Status tracking
11. SMS notifications for major events
12. Maintenance personnel task updates
13. Action taken and materials-used recording
14. Completion confirmation and feedback
15. Basic reports and filters

### 4.2 Out of Scope for MVP

The following will be future enhancements:

1. Web-based admin dashboard
2. Multi-campus deployment
3. Offline mode and data synchronization
4. Preventive maintenance automation
5. QR code or barcode scanning
6. Full inventory/procurement management
7. Tool borrowing and returning
8. GPS tracking
9. Real-time chat
10. Student-submitted requests
11. Advanced analytics and predictive maintenance
12. Complex multi-level approval workflow

---

## 5. Target Users

### 5.1 PIC / Office Representative

The PIC or Office Representative is the official request submitter for a college, office, or department.

Responsibilities:
- Submit maintenance requests
- Provide location, category, description, urgency, and optional photo
- Track request status
- Receive SMS updates
- Confirm completion
- Submit feedback or remarks

### 5.2 GESU Staff / Foreman

The GESU Staff / Foreman reviews, assesses, prioritizes, schedules, and assigns maintenance requests.

Responsibilities:
- View all submitted requests
- Assess urgency and priority
- Approve request for action
- Queue requests
- Schedule service
- Assign maintenance personnel
- Update request status
- Mark work as completed or for confirmation
- Review reports

### 5.3 Maintenance Personnel

Maintenance Personnel perform the assigned repair or service.

Responsibilities:
- View assigned tasks
- Start work
- Update progress
- Record action taken
- Record materials used
- Mark task as completed for verification

### 5.4 System Admin

The System Admin manages the app’s master data and user access.

Responsibilities:
- Manage users
- Manage roles
- Manage offices/colleges
- Manage categories
- Manage personnel records
- View system reports

---

## 6. User Stories

### PIC / Office Representative

1. As a PIC, I want to submit a maintenance request through the Android app so that I do not need to rely only on paper forms or manual follow-ups.
2. As a PIC, I want to attach an optional photo so that the maintenance staff can better understand the problem.
3. As a PIC, I want to receive SMS updates so that I know the status of the request.
4. As a PIC, I want to confirm completion so that GESU can close the request properly.
5. As a PIC, I want to submit feedback so that service quality can be evaluated.

### GESU Staff / Foreman

1. As GESU Staff/Foreman, I want to view all submitted requests so that I can review concerns in one place.
2. As GESU Staff/Foreman, I want to assess urgency so that critical issues can be prioritized.
3. As GESU Staff/Foreman, I want to schedule requests and assign personnel so that the maintenance work can be organized.
4. As GESU Staff/Foreman, I want to monitor request status so that pending and completed tasks can be tracked.
5. As GESU Staff/Foreman, I want to generate reports so that request history can support planning and accountability.

### Maintenance Personnel

1. As maintenance personnel, I want to view my assigned tasks so that I know what work to perform.
2. As maintenance personnel, I want to update task progress so that GESU and the requester can monitor the work.
3. As maintenance personnel, I want to record actions taken and materials used so that the repair history is documented.

### System Admin

1. As System Admin, I want to register offices and users so that only authorized personnel can access the system.
2. As System Admin, I want to manage categories so that maintenance requests are classified properly.
3. As System Admin, I want to maintain user roles so that users can access only the functions assigned to them.

---

## 7. Functional Requirements

### FR-001: Authentication

The system shall allow authorized users to log in using registered credentials.

Minimum fields:
- Username or employee ID
- Password
- Role

Acceptance criteria:
- Valid users can log in successfully.
- Invalid users cannot access the system.
- Users are redirected to the correct role-based screen after login.

---

### FR-002: User Management

The system shall allow the System Admin to create, edit, activate, deactivate, and view user accounts.

User fields:
- Full name
- Employee ID or username
- Role
- Office/college
- Contact number
- Account status

Acceptance criteria:
- Admin can add and update users.
- Deactivated users cannot log in.
- User role controls available features.

---

### FR-003: Office/College Registration

The system shall allow the System Admin to register offices, colleges, or departments within BPSU Main Campus.

Office/college fields:
- Office/college name
- Location/building
- Contact person
- Contact number
- Active/inactive status

Acceptance criteria:
- Requests can be linked to an office/college.
- Inactive offices cannot submit new requests.

---

### FR-004: Maintenance Category Management

The system shall provide predefined categories for maintenance requests.

Initial categories:
1. Electrical
2. Plumbing / Water / Sanitation
3. Building / Classroom / Structural
4. HVAC / Air-conditioning
5. Furniture / Equipment
6. Grounds / Landscaping
7. Janitorial / Cleaning
8. Pick-up / Transfer / Hauling
9. Others

Acceptance criteria:
- Admin can manage categories.
- PIC must select one category when submitting a request.
- Reports can be filtered by category.

---

### FR-005: Submit Maintenance Request

The system shall allow the PIC / Office Representative to submit a maintenance request.

Required fields:
- Office/college
- Location/building
- Room/area
- Category
- Description of problem
- Urgency level
- Preferred date/time, if applicable
- Contact person
- Contact number

Optional fields:
- Photo attachment
- Additional remarks

Acceptance criteria:
- Request cannot be submitted without required fields.
- The system generates a unique request number.
- The request status starts as `Submitted`.
- SMS is sent to GESU Staff/Foreman when applicable.

---

### FR-006: Request Viewing and Tracking

The system shall allow users to view maintenance requests according to their role.

Acceptance criteria:
- PIC can view requests submitted by their office.
- GESU Staff/Foreman can view all requests.
- Maintenance Personnel can view assigned requests only.
- Request details show status history, schedule, assigned personnel, action taken, and feedback.

---

### FR-007: Initial Assessment and Priority Assignment

The system shall allow GESU Staff/Foreman to assess the severity and urgency of a request.

Priority levels:
- Low
- Normal
- High
- Emergency

Assessment fields:
- Assessed by
- Assessment remarks
- Priority level
- Safety risk: Yes/No
- Needs inspection: Yes/No

Acceptance criteria:
- GESU Staff/Foreman can update priority.
- Emergency requests appear at the top of the queue.
- Assessment action is saved in the status log.

---

### FR-008: Queue Management

The system shall display requests in a queue based on priority and submission date.

Queue order recommendation:
1. Emergency
2. High
3. Normal
4. Low
5. Earlier submitted requests first within the same priority

Acceptance criteria:
- GESU Staff/Foreman can view pending requests by priority.
- Queue can be filtered by category, office, and status.

---

### FR-009: Scheduling and Assignment

The system shall allow GESU Staff/Foreman to schedule maintenance work and assign personnel.

Scheduling fields:
- Scheduled date
- Scheduled time
- Assigned personnel
- Schedule remarks

Acceptance criteria:
- Request status changes to `Scheduled` after schedule is saved.
- Assigned personnel can view the request.
- SMS is sent to the PIC and assigned personnel.

---

### FR-010: Status Tracking

The system shall track the lifecycle of each request.

Primary status flow:
`Submitted → Received → Assessed → Scheduled → In Progress → Completed → Confirmed`

Optional statuses:
- On Hold
- Cancelled
- Reopened

Acceptance criteria:
- Only authorized roles can update status.
- Status updates are timestamped.
- The system stores who made each update.
- PIC receives SMS for major status changes.

---

### FR-011: Work Update by Maintenance Personnel

The system shall allow assigned maintenance personnel to update their task.

Work update fields:
- Start time
- End time
- Work status
- Action taken
- Remarks
- Materials used

Acceptance criteria:
- Personnel can update only assigned requests.
- Action taken is required before marking work as completed.
- Work update is visible to GESU Staff/Foreman.

---

### FR-012: Materials Used Recording

The system shall allow maintenance personnel or GESU Staff/Foreman to record materials used.

Material fields:
- Material name
- Quantity used
- Unit
- Remarks

Acceptance criteria:
- Materials used are linked to the request.
- Materials used appear in reports.
- No full procurement or stock management is required in the MVP.

---

### FR-013: SMS Notification

The system shall send SMS notifications for important request events.

Recommended events:
1. Request submitted
2. Emergency request submitted
3. Request scheduled
4. Request in progress
5. Request completed
6. Request confirmed/closed

Acceptance criteria:
- SMS contains request number, status, and essential details.
- SMS log records recipient, message, event, and timestamp.
- Failed SMS sending does not block request processing.

Example SMS:
`BPSU Maintenance: Request MR-2026-001 has been scheduled on March 12, 2026 at 9:00 AM. Category: Electrical.`

---

### FR-014: Completion Confirmation and Feedback

The system shall allow the PIC to confirm whether the service was completed satisfactorily.

Feedback fields:
- Completion confirmation: Yes/No
- Rating
- Remarks
- Date confirmed

Acceptance criteria:
- PIC can confirm completion after request is marked Completed.
- Confirmed request status changes to `Confirmed`.
- If not satisfactory, request may be marked `Reopened`.

---

### FR-015: Reports

The system shall generate basic reports.

Report filters:
- Date range
- Office/college
- Category
- Status
- Priority
- Assigned personnel

Report contents:
- Request number
- Office/college
- Category
- Location
- Status
- Priority
- Date submitted
- Date scheduled
- Date completed
- Assigned personnel
- Action taken
- Materials used
- Feedback/rating

Acceptance criteria:
- GESU Staff/Foreman and Admin can view reports.
- Reports can be filtered.
- Exporting may be added if time allows.

---

## 8. Non-Functional Requirements

### NFR-001: Usability

The app shall be simple and easy to use for non-technical users.

Acceptance criteria:
- Request submission can be completed in a few screens.
- Buttons and labels are clear.
- Required fields are marked.

### NFR-002: Reliability

The system shall store request records consistently.

Acceptance criteria:
- Submitted requests are saved in the database.
- Status logs are not lost when status changes.
- SMS failure does not delete or cancel the request.

### NFR-003: Performance Efficiency

The app shall load essential screens within an acceptable time under normal network conditions.

Acceptance criteria:
- Login, request list, and request details load without noticeable delay during testing.
- Reports with filters return results within a reasonable time for MVP data size.

### NFR-004: Security

The system shall protect records through login and role-based access.

Acceptance criteria:
- Users cannot access screens outside their role.
- Passwords are not stored in plain text.
- Only authorized users can update request status.

### NFR-005: Maintainability

The codebase shall use clear structure and naming.

Acceptance criteria:
- Modules are separated by responsibility.
- Status values and categories are centralized.
- Code follows consistent style.

### NFR-006: Data Privacy

The system shall protect employee names, office details, contact numbers, and request records.

Acceptance criteria:
- Contact numbers are visible only to authorized users.
- Reports are accessible only to GESU Staff/Foreman and Admin.
- No private data is exposed publicly.

---

## 9. Request Workflow

### 9.1 Normal Request Flow

1. Employee reports issue to immediate superior or PIC.
2. PIC submits request through Android app.
3. System assigns request number and status `Submitted`.
4. GESU Staff/Foreman receives SMS or in-app notice.
5. GESU Staff/Foreman reviews and marks request `Received`.
6. GESU Staff/Foreman assesses priority and marks request `Assessed`.
7. GESU Staff/Foreman schedules service and assigns personnel.
8. System marks request `Scheduled` and sends SMS to PIC and assigned personnel.
9. Maintenance Personnel starts work and marks request `In Progress`.
10. Maintenance Personnel records action taken and materials used.
11. GESU Staff/Foreman or personnel marks request `Completed`.
12. PIC receives SMS and confirms completion.
13. System marks request `Confirmed`.
14. Record becomes available for reports.

### 9.2 Emergency Request Flow

1. PIC submits request and marks urgency as Emergency, or GESU Staff/Foreman upgrades it to Emergency.
2. System sends urgent SMS to GESU Staff/Foreman.
3. GESU Staff/Foreman prioritizes the request.
4. Maintenance personnel is assigned immediately when possible.
5. Temporary safety measures may be noted in the action log.
6. Work is completed, verified, documented, and confirmed.

---

## 10. Status Definitions

| Status | Meaning | Allowed Actor |
|---|---|---|
| Submitted | Request has been submitted by PIC | PIC |
| Received | GESU has acknowledged the request | GESU Staff/Foreman |
| Assessed | Request has been reviewed and prioritized | GESU Staff/Foreman |
| Scheduled | Date/time and personnel have been assigned | GESU Staff/Foreman |
| In Progress | Maintenance personnel has started the task | Maintenance Personnel |
| Completed | Work has been done and is ready for confirmation | Maintenance Personnel or GESU Staff/Foreman |
| Confirmed | PIC confirms satisfactory completion | PIC |
| On Hold | Request cannot proceed temporarily | GESU Staff/Foreman |
| Cancelled | Request is invalid or no longer needed | GESU Staff/Foreman |
| Reopened | PIC reports that the issue was not resolved | PIC or GESU Staff/Foreman |

---

## 11. Recommended Data Model

### users

- id
- full_name
- employee_id
- username
- password_hash
- role_id
- office_id
- contact_number
- status
- created_at
- updated_at

### roles

- id
- role_name
- description

### offices

- id
- office_name
- building
- contact_person
- contact_number
- status
- created_at
- updated_at

### categories

- id
- category_name
- description
- status

### maintenance_requests

- id
- request_number
- office_id
- requested_by_user_id
- category_id
- location_building
- room_area
- description
- urgency_level
- priority_level
- current_status
- photo_path
- preferred_schedule
- assessment_remarks
- assigned_to_user_id
- scheduled_date
- scheduled_time
- completion_date
- created_at
- updated_at

### request_status_logs

- id
- request_id
- old_status
- new_status
- remarks
- updated_by_user_id
- created_at

### work_updates

- id
- request_id
- personnel_user_id
- start_time
- end_time
- action_taken
- remarks
- created_at

### materials_used

- id
- request_id
- material_name
- quantity
- unit
- remarks
- created_at

### sms_logs

- id
- request_id
- recipient_number
- message
- event_type
- sending_status
- created_at

### feedback

- id
- request_id
- confirmed_by_user_id
- is_satisfactory
- rating
- remarks
- created_at

---

## 12. Tech Stack

Because the project is limited to Android only, the recommended development stack is:

### Android App

- Language: Kotlin or Java
- UI: XML layouts or Jetpack Compose
- Architecture: MVVM recommended
- Local storage: Room or SharedPreferences for session/basic cache
- API communication: Retrofit
- Image handling: Android image picker/camera intent

### Backend and Database

The system still needs a backend/database for multi-user access and request tracking.

Recommended beginner-friendly options:
- Backend: PHP Laravel, Node.js Express, or Firebase
- Database: MySQL, PostgreSQL, or Firebase Firestore
- SMS: SMS gateway API such as Semaphore or another approved provider

Selected MVP implementation stack:
- Android + Laravel API + MySQL + Laravel Sanctum bearer-token authentication
- SMS notification handling will be log-first with reusable message templates until the final gateway provider is selected.

---

## 13. Commands

Exact commands depend on the selected stack. Initial commands are:

### Android

```bash
./gradlew clean
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedAndroidTest
```

### If Firebase is Used

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

### If Laravel Backend is Used

```bash
composer install
php artisan migrate
php artisan serve
php artisan test --compact
php artisan test --compact --filter=ApiTokenFoundationTest
```

### If Node.js Backend is Used

```bash
npm install
npm run dev
npm run build
npm test -- --coverage
npm run lint
```

---

## 14. Project Structure

### Android Project

```text
maintenance-reporting-app/
  app/
    src/
      main/
        java/com/bpsu/maintenance/
          data/
            model/
            repository/
            remote/
            local/
          domain/
            usecase/
          ui/
            auth/
            dashboard/
            requests/
            schedule/
            reports/
            admin/
          util/
        res/
          layout/
          drawable/
          values/
      test/
      androidTest/
  docs/
    spec.md
    database-design.md
    user-manual.md
```

### Backend Project, if used

```text
backend/
  src/
    controllers/
    routes/
    services/
    models/
    middleware/
  tests/
  database/
  docs/
```

---

## 15. Code Style

### Kotlin Example

```kotlin
data class MaintenanceRequest(
    val id: String = "",
    val requestNumber: String = "",
    val officeId: String = "",
    val categoryId: String = "",
    val locationBuilding: String = "",
    val roomArea: String = "",
    val description: String = "",
    val urgencyLevel: UrgencyLevel = UrgencyLevel.NORMAL,
    val status: RequestStatus = RequestStatus.SUBMITTED,
    val requestedByUserId: String = ""
)

enum class RequestStatus {
    SUBMITTED,
    RECEIVED,
    ASSESSED,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CONFIRMED,
    ON_HOLD,
    CANCELLED,
    REOPENED
}
```

Code conventions:
- Use clear domain names such as `MaintenanceRequest`, `StatusLog`, `SmsLog`, and `MaterialsUsed`.
- Avoid unclear names such as `Data1`, `Temp`, `Obj`, or `Info`.
- Keep UI code separate from data access code.
- Store status values in enums or constants.
- Validate all user inputs before saving.

---

## 16. Testing Strategy

### 16.1 Unit Testing

Test:
- Required field validation
- Status transition rules
- Priority sorting
- SMS message formatting
- Report filter logic

### 16.2 Integration Testing

Test:
- Login and role redirection
- Request submission and database save
- Status update and status log creation
- Schedule assignment and SMS logging
- Feedback confirmation

### 16.3 Manual Testing

Test using role-based accounts:
- PIC submits request
- GESU Staff/Foreman assesses request
- GESU Staff/Foreman assigns personnel
- Maintenance Personnel updates work
- PIC confirms completion
- Admin views reports

### 16.4 User Acceptance Testing

Evaluate with intended users using criteria such as:
- Functionality
- Usability
- Reliability
- Performance efficiency
- Security
- Maintainability
- Overall satisfaction

---

## 17. Boundaries

### Always Do

- Validate all required fields.
- Use role-based access.
- Save all request status changes in logs.
- Record who performed each update.
- Record action taken before marking work as completed.
- Protect employee contact numbers and request data.
- Keep the MVP limited to Android and Main Campus.

### Ask First

- Adding a web dashboard.
- Adding multi-campus support.
- Adding students as direct requesters.
- Adding offline mode.
- Adding full inventory or procurement.
- Adding QR/barcode features.
- Changing the approval workflow.
- Changing SMS recipients or SMS events.

### Never Do

- Do not expose private contact numbers publicly.
- Do not allow unauthorized users to update requests.
- Do not delete completed request records without authorization.
- Do not mark requests confirmed without PIC confirmation.
- Do not include out-of-scope features unless approved.
- Do not store passwords in plain text.

---

## 18. Success Criteria

The MVP is successful when:

1. PICs can log in and submit maintenance requests using the Android app.
2. Requests are assigned a unique request number.
3. GESU Staff/Foreman can assess priority, schedule work, and assign personnel.
4. Maintenance Personnel can view assigned tasks and record action taken.
5. Materials used can be recorded for each request.
6. Request status can be tracked from Submitted to Confirmed.
7. SMS notifications are sent for major status events.
8. PICs can confirm completion and provide feedback.
9. GESU Staff/Foreman or Admin can generate basic reports.
10. The system is evaluated as acceptable by intended users in terms of functionality, usability, reliability, efficiency, security, maintainability, and overall satisfaction.

---

## 19. Statement of the Problem

### General Problem

How may an Android-Based Maintenance Reporting System with SMS Notifications be designed, developed, and evaluated to improve the maintenance request submission, assessment, scheduling, monitoring, notification, documentation, and reporting process of Bataan Peninsula State University – Main Campus?

### Specific Questions

1. What is the current maintenance reporting process of BPSU Main Campus in terms of:
   - request submission;
   - initial assessment;
   - prioritization;
   - scheduling;
   - assignment of maintenance personnel;
   - service execution;
   - completion confirmation;
   - documentation and reporting?

2. What problems are encountered in the current maintenance reporting process in terms of:
   - request tracking;
   - communication of request status;
   - prioritization of urgent concerns;
   - scheduling and personnel assignment;
   - documentation of actions taken;
   - recording of materials used;
   - report generation?

3. What functional requirements should be included in the proposed Android-based system in terms of:
   - user login and role-based access;
   - office/college registration;
   - maintenance request submission;
   - category classification;
   - urgency assessment;
   - queuing and scheduling;
   - personnel assignment;
   - status monitoring;
   - SMS notification;
   - materials-used recording;
   - feedback and completion confirmation;
   - report generation?

4. What non-functional requirements should be considered in the development of the proposed system in terms of:
   - usability;
   - reliability;
   - performance efficiency;
   - security;
   - maintainability;
   - data privacy?

5. How may the Android-Based Maintenance Reporting System with SMS Notifications be designed and developed based on the identified requirements?

6. What is the level of acceptability of the developed system as evaluated by intended users in terms of:
   - functionality;
   - usability;
   - reliability;
   - efficiency;
   - security;
   - maintainability;
   - overall satisfaction?

7. What improvement may be observed after using the proposed system in terms of:
   - request tracking;
   - communication;
   - scheduling;
   - documentation;
   - SMS notification;
   - report generation?

---

## 20. Recommended Implementation Plan

### Phase 1: Setup and Foundation

Build:
- Project setup
- Database setup
- Authentication
- Role-based navigation
- User and office seed data

Verification:
- Users can log in and open correct dashboards.

### Phase 2: Request Submission

Build:
- Category list
- Request submission form
- Optional photo upload
- Request number generation
- PIC request list

Verification:
- PIC can submit and view requests.

### Phase 3: GESU Assessment and Queue

Build:
- GESU request list
- Request detail view
- Assessment form
- Priority assignment
- Queue sorting

Verification:
- GESU can assess and prioritize requests.

### Phase 4: Scheduling and Assignment

Build:
- Schedule form
- Personnel assignment
- Assigned task list

Verification:
- Assigned personnel can view their tasks.

### Phase 5: Work Update and Completion

Build:
- Start task
- Update progress
- Record action taken
- Record materials used
- Mark completed

Verification:
- Request can move to Completed status with recorded work details.

### Phase 6: SMS Notification

Build:
- SMS templates
- SMS trigger events
- SMS log

Verification:
- SMS is sent or logged for required events.

### Phase 7: Feedback and Reports

Build:
- PIC confirmation
- Feedback form
- Report filters
- Summary report view

Verification:
- Completed requests can be confirmed and included in reports.

### Phase 8: Post-MVP Android UX Navigation

Build:
- Dedicated role workflow screens as primary landing (no intermediary Home screens)
- Bottom navigation: primary workflow tab + Account tab per role
- Requester: FAB for new request, tabbed request list (Active/Completed/History), drill-in detail with feedback
- Coordinator: scrollable-tab queue (All/Submitted/Received/Assessed/Scheduled), drill-in assessment + date/time picker scheduling
- Technician: task list with priority accent bars, drill-in status-based work detail
- Admin/Coordinator reports: collapsible chip-based filters (status/priority/date pickers), expandable result rows
- Shared Account screen with profile info and sign-out confirmation dialog
- Material 3 design system: status chips, priority badges, icons, proper TopAppBar
- Light theme default

Requester screens:
- Requests (tabbed: Active / Completed / History) + FAB
- New Request (with required field indicators)
- Request Detail (header + icon rows + feedback button)
- Feedback (dedicated screen)
- Account

Maintenance Coordinator screens:
- Request Queue (scrollable status tabs + accent-bar cards)
- Request Detail / Assessment
- Schedule & Assign (date picker + time picker + personnel chips)
- Reports (collapsible chip filters + expandable rows)
- Account

Technician screens:
- Assigned Tasks (accent-bar cards with icons + formatted schedule)
- Task Detail (status-based: Start Work / Record Update + Complete)
- Account

Admin screens:
- Reports (same as Coordinator reports)
- Account

Verification:
- Existing request workflow remains functional end-to-end.
- Users can move between dedicated screens and return without losing obvious context.
- Android role labels use user-facing display names while backend role codes remain unchanged.
- Android unit tests and debug build pass.

---

## 21. Task Breakdown

### Phase 4 Implementation Progress

Implementation follows the approved Phase 3 task order, starting with the Laravel API foundation before Android integration.

#### Completed Task 1: Backend API/Auth Foundation

Completed on: June 27, 2026

Implemented:
- Added Laravel Sanctum as the API token-auth dependency.
- Registered Laravel API routing through `routes/api.php`.
- Added the Sanctum `personal_access_tokens` migration.
- Added `HasApiTokens` support to the backend `User` model.
- Added versioned API foundation endpoints:
  - `GET /api/v1/health`
  - `GET /api/v1/me` protected by `auth:sanctum`

Verification:
```bash
php artisan test --compact --filter=ApiTokenFoundationTest
```

Result:
- 2 tests passed.
- Authenticated bearer-token access succeeds.
- Unauthenticated access is rejected.

#### Completed Task 2: Backend Domain Schema and Seeds

Completed on: June 27, 2026

Implemented:
- Added Laravel migrations for the MVP maintenance domain:
  - `roles`
  - `offices`
  - `categories`
  - `maintenance_requests`
  - `request_status_logs`
  - `work_updates`
  - `materials_used`
  - `sms_logs`
  - `feedback`
- Extended `users` with employee ID, username, role, office, contact number, and account status.
- Seeded the four MVP roles: Admin, GESU, Maintenance Personnel, and PIC.
- Seeded the nine approved maintenance categories.
- Seeded starter BPSU offices and sample role-based accounts.

Implementation note:
- The Laravel backend keeps Laravel's default `users.name` and `users.email` fields and adds the BPSU-specific account fields from the spec.
- Scheduling is stored as `scheduled_at` in the backend schema to keep date and time together for API use.

Verification:
```bash
php artisan test --compact --filter=DomainSchemaTest
```

Result:
- 2 tests passed.
- Domain tables expose the required MVP columns.
- Seeder creates required roles, categories, offices, and sample active accounts.

#### Completed Task 3: Backend Login and Role Authorization

Completed on: June 27, 2026

Implemented:
- Added Android-facing authentication endpoints:
  - `POST /api/v1/auth/login`
  - `POST /api/v1/auth/logout`
  - `GET /api/v1/me`
- Login accepts username, employee ID, or email with password.
- Active users receive a Laravel Sanctum bearer token.
- Inactive users are rejected before token creation.
- Added `role` API middleware for role-protected routes.
- Added an Admin-only API health route to prove role middleware behavior:
  - `GET /api/v1/admin/health`
- Added `Role` and `Office` Eloquent models plus user relationships for auth payloads and role checks.

Verification:
```bash
php artisan test --compact --filter=ApiAuthenticationTest
```

Result:
- 5 tests passed.
- Login returns token and role-aware user payload.
- Logout revokes the active API token.
- Admin-only routes allow Admin users and reject PIC users.

#### Completed Task 4: Android App Shell and Dependencies

Completed on: June 27, 2026

Implemented:
- Replaced the default Android starter greeting with the BPSU Maintenance Reporting System shell.
- Added a BPSU-styled login surface using the `bpsu-style-references` visual direction:
  - red and white university palette
  - BPSU seal in the app header
  - restrained gray panels similar to the BPSU site reference
- Added role dashboard preview states for PIC, GESU, Maintenance Personnel, and Admin.
- Added default local Laravel API base URL: `http://10.0.2.2:8000/api/v1`.
- Updated the Android app name to `BPSU Maintenance`.
- Added Android unit tests for role dashboard labels and default API URL.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build succeeded.
- Starter greeting was removed from the main experience.

#### Completed Task 5: Android Login Flow

Completed on: June 27, 2026

Implemented:
- Added Android auth request/session/user models matching the Laravel login response.
- Added a small platform HTTP auth client that posts to `POST /api/v1/auth/login`.
- Added login response parsing for Sanctum token, user profile, and MVP role.
- Added internet permission for Android API access.
- Wired the login screen to:
  - submit username/employee ID/email and password
  - show loading state
  - show API/login errors
  - keep the returned token in the in-memory session
  - route successful users to the role dashboard returned by the backend
- Kept role dashboard previews available for UI review before a backend server/device is running.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build succeeded.
- Login response parser validates the Laravel auth payload.

Manual verification:
- Seeded users can log in from a physical Android device using the local Laravel API.

#### Completed Task 6: Backend Master Data APIs

Completed on: June 27, 2026

Implemented:
- Added authenticated list endpoints:
  - `GET /api/v1/offices`
  - `GET /api/v1/categories`
- Added Admin-only master-data endpoints:
  - `GET /api/v1/admin/users`
  - `POST /api/v1/admin/users`
  - `PATCH /api/v1/admin/users/{user}`
  - `POST /api/v1/admin/offices`
  - `PATCH /api/v1/admin/offices/{office}`
  - `POST /api/v1/admin/categories`
  - `PATCH /api/v1/admin/categories/{category}`
- Added a `Category` model.
- Added master-data validation for unique names/user identifiers and active/inactive statuses.
- Kept write operations protected by `auth:sanctum` plus the `admin` role middleware.

Verification:
```bash
php artisan test --compact --filter=MasterDataApiTest
php artisan test --compact
```

Result:
- 14 backend tests passed.
- Authenticated users can list active offices and categories.
- Admin users can create and activate/deactivate master data.
- Non-admin users are rejected from master-data write endpoints.

#### Completed Task 7: Backend Request Submission API

Completed on: June 27, 2026

Implemented:
- Added a PIC-only request submission endpoint:
  - `POST /api/v1/requests`
- Added request persistence for required submission fields:
  - office
  - category
  - location/building
  - room/area
  - description
  - urgency level
  - preferred schedule
  - contact person
  - contact number
  - optional photo path
  - optional additional remarks
- Added generated request numbers using the `MR-{YYYY}-{0001}` format.
- New requests start as `submitted`.
- Added initial `request_status_logs` records for submitted requests.
- Added log-first SMS records for active GESU users on request submission.
- Added Eloquent models for maintenance requests, request status logs, and SMS logs.

Implementation note:
- The request table now stores `contact_person`, `contact_number`, and `additional_remarks` because these fields are required by FR-005.

Verification:
```bash
php artisan test --compact --filter=RequestSubmissionApiTest
php artisan test --compact
```

Result:
- 17 backend tests passed.
- PIC users can submit maintenance requests.
- Non-PIC users are rejected from request submission.
- Required submission fields are validated.
- Request submission creates the initial status log and SMS log.

#### Completed Task 8: Android PIC Request Submission and Tracking

Completed on: June 27, 2026

Implemented:
- Added Android request models and parsers for:
  - office options
  - category options
  - submitted maintenance request summaries
- Added an Android request API client for:
  - `GET /api/v1/offices`
  - `GET /api/v1/categories`
  - `POST /api/v1/requests`
- Added a PIC request submission panel using English labels and BPSU-style visual treatment:
  - red section headers
  - white form surface
  - restrained gray status bands
  - compact request tracking rows
- PIC users can select office and category values from backend master data.
- Location/building is prefilled from the selected office when available.
- The form validates required fields before submission.
- Newly submitted requests appear in a recent request tracking list for the current app session.
- PIC dashboard preview is available from the login screen for UI review.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build succeeded.
- Request parser tests cover master-data payloads, submitted request payloads, and required-field validation.

#### Completed Task 9: Backend GESU Assessment and Queue

Completed on: June 27, 2026

Implemented:
- Added GESU-only queue and assessment endpoints:
  - `GET /api/v1/gesu/requests/queue`
  - `PATCH /api/v1/gesu/requests/{maintenanceRequest}/receive`
  - `PATCH /api/v1/gesu/requests/{maintenanceRequest}/assessment`
- Queue results include request number, office, category, requester, location, urgency, priority, status, assessment remarks, and creation time.
- Queue ordering follows Emergency, High, Normal, Low, then earlier submitted first.
- GESU can mark submitted requests as `received`.
- GESU can set `priority_level` and `assessment_remarks`, moving requests to `assessed`.
- Receive and assessment actions create `request_status_logs` records.
- GESU endpoints are protected by `auth:sanctum` plus the `gesu` role middleware.

Verification:
```bash
php artisan test --compact --filter=AssessmentQueueApiTest
php artisan test --compact
```

Result:
- 21 backend tests passed.
- GESU queue ordering is verified by priority and submission time.
- Receive and assessment status logs are verified.
- Non-GESU users are rejected from GESU queue and assessment actions.

#### Completed Task 10: Android GESU Queue and Assessment Screens

Completed on: June 27, 2026

Implemented:
- Added an Android GESU request queue for users with the `gesu` role.
- Connected the queue screen to `GET /api/v1/gesu/requests/queue`.
- Added receive action support through `PATCH /api/v1/gesu/requests/{maintenanceRequest}/receive`.
- Added assessment priority and remarks submission through `PATCH /api/v1/gesu/requests/{maintenanceRequest}/assessment`.
- Added parser and validation coverage for GESU queue payloads and assessment remarks.
- Kept the GESU UI aligned with the BPSU style reference: red section header, white work surfaces, restrained gray panels, and compact action controls.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build passed.
- Manual GESU assessment flow remains pending on a physical device.

#### Completed Task 11: Backend Scheduling and Assignment

Completed on: June 27, 2026

Implemented:
- Added GESU-only schedule endpoint:
  - `PATCH /api/v1/gesu/requests/{maintenanceRequest}/schedule`
- Schedule action requires an assessed request, an active maintenance personnel account, and a schedule date/time.
- Scheduling sets `assigned_to_user_id`, `scheduled_at`, and `current_status` to `scheduled`.
- Scheduling creates a `request_status_logs` record.
- Scheduling creates a log-first `sms_logs` record for the assigned personnel notification.
- Added personnel assigned-task endpoint:
  - `GET /api/v1/personnel/tasks`
- Personnel task results are limited to the authenticated personnel user and active assigned work statuses.

Verification:
```bash
php artisan test --compact --filter=SchedulingAssignmentApiTest
php artisan test --compact
```

Result:
- 24 backend tests passed.
- GESU scheduling and assignment are verified.
- Personnel assigned-task filtering is verified.
- Non-GESU users are rejected from scheduling actions.

#### Completed Task 12: Android Scheduling and Personnel Task List

Completed on: June 27, 2026

Implemented:
- Added GESU personnel listing support for the Android scheduling selector:
  - `GET /api/v1/gesu/personnel`
- Flattened scheduled assignment fields in GESU request payloads for mobile parsing:
  - `assigned_to_id`
  - `assigned_to_name`
  - `scheduled_at`
- Added Android models, validation, and parsers for personnel options, schedule drafts, scheduled request data, and personnel tasks.
- Added GESU schedule controls below the request assessment panel.
- Added personnel assigned-task panel for maintenance personnel users.
- Kept the scheduling and personnel panels aligned with the existing BPSU-styled Android UI: red section headers, white work cards, compact controls, and gray status bands.

Verification:
```bash
php artisan test --compact --filter=SchedulingAssignmentApiTest
php artisan test --compact
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Backend tests passed: 26 tests, 116 assertions.
- Android unit tests passed.
- Android debug build passed.
- Manual GESU-to-personnel assignment flow remains pending on a physical device.

#### Completed Task 13: Backend Work Updates, Materials, and Completion

Completed on: June 28, 2026

Implemented:
- Added personnel-only work lifecycle endpoints:
  - `PATCH /api/v1/personnel/tasks/{maintenanceRequest}/start`
  - `POST /api/v1/personnel/tasks/{maintenanceRequest}/work-updates`
  - `PATCH /api/v1/personnel/tasks/{maintenanceRequest}/complete`
- Added Eloquent models for `work_updates` and `materials_used`.
- Assigned personnel can move scheduled work to `in_progress`.
- Assigned personnel can record action taken, remarks, and materials used.
- Completing work requires at least one recorded action taken.
- Completion moves requests to `completed`, stores `completion_date`, and creates a status log.
- Personnel cannot update tasks assigned to another user.

Verification:
```bash
php artisan test --compact --filter=WorkUpdateApiTest
php artisan test --compact
```

Result:
- Backend tests passed: 30 tests, 129 assertions.
- Personnel start, work update, material recording, completion, and assignment protection are verified.

#### Completed Task 14: Android Personnel Work Update Flow

Completed on: June 28, 2026

Implemented:
- Added Android work update models, validation, parser coverage, and JSON payload generation for action taken, remarks, materials, and completion state.
- Added Android API client calls for starting assigned work, recording work updates, and completing assigned work.
- Added selectable personnel task cards so personnel can review one assigned task at a time.
- Added the personnel work panel for start remarks, action taken, work remarks, material entry, and completion remarks.
- Kept the completion action disabled until action details are recorded in the current work session.
- Matched the BPSU maintenance style reference with compact red section headers, white task surfaces, gray status bands, and restrained form controls.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build passed.
- Manual personnel work completion flow remains pending on a physical device.

#### Completed Task 15: Backend Feedback and Reports

Completed on: June 28, 2026

Implemented:
- Added PIC feedback endpoints:
  - `POST /api/v1/pic/requests/{maintenanceRequest}/confirm`
  - `POST /api/v1/pic/requests/{maintenanceRequest}/reopen`
- Added backend feedback persistence for satisfactory confirmation, unsatisfactory reopen, rating, remarks, and confirming PIC.
- Completion confirmation moves completed requests to `confirmed` and creates a status log.
- Unsatisfactory feedback moves completed requests to `reopened` and creates a status log.
- Added the GESU/Admin request report endpoint:
  - `GET /api/v1/reports/requests`
- Reports support MVP filters for date range, office, category, status, priority, and assigned personnel.
- Report rows include request number, office, category, status, priority, dates, assigned personnel, action taken, materials used, and feedback when available.
- Report access is restricted to GESU and Admin accounts.

Verification:
```bash
php artisan test --compact --filter=FeedbackReportsApiTest
php artisan test --compact
```

Result:
- Backend tests passed: 35 tests, 148 assertions.
- PIC confirmation, reopening, feedback persistence, report filtering, and report role protection are verified.

#### Completed Task 16: Android Feedback and Reports Screens

Completed on: June 28, 2026

Implemented:
- Added a PIC request tracking API load path so signed-in PIC users can retrieve their own submitted and completed requests.
- Added Android feedback models, validation, JSON payload generation, and response parsing for confirmation and reopening.
- Added PIC feedback UI for completed requests with rating, remarks, confirm, and reopen actions.
- Added Android report models, report filter query generation, and report response parsing for action taken, materials, and feedback.
- Added GESU/Admin report screens with date, office, category, status, priority, and personnel filters.
- Added report rows showing request number, office, category, status, priority, dates, personnel, action taken, materials, and feedback when available.
- Matched the BPSU style reference with compact red headers, white work surfaces, gray status bands, and dense form controls.

Implementation note:
- The Android feedback flow required a small backend support endpoint, `GET /api/v1/requests`, so PIC users can load their own requests after login rather than relying only on in-session submissions.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
php artisan test --compact
```

Result:
- Android unit tests passed.
- Android debug build passed.
- Backend tests passed: 36 tests, 153 assertions.
- Manual submit-to-report end-to-end flow remains pending on a physical device.

---

#### Completed Task 17: SMS Template and Failure Handling Pass

Completed on: June 28, 2026

Implemented:
- Added centralized SMS message templates for submitted, emergency, scheduled, in-progress, completed, and confirmed request events.
- Added a provider-facing SMS gateway contract with a log-only default driver for the MVP.
- Added an SMS notification service that records recipient number, message, event type, sending status, and timestamps through `sms_logs`.
- Updated request submission, scheduling, personnel start/completion, and PIC confirmation workflows to create SMS logs for major events.
- Added failure handling so a fake/provider sending failure records `failed` where possible without rolling back the request workflow.
- Updated scheduling notifications to log both assigned personnel and PIC recipients.

Implementation note:
- No real SMS vendor is wired yet. The gateway boundary is isolated behind `App\Services\Sms\SmsGateway` so a production provider can replace the log-only driver later.

Verification:
```bash
php artisan test --compact --filter=SmsNotificationTest
php artisan test --compact
```

Result:
- Focused SMS notification tests passed: 3 tests, 35 assertions.
- Backend tests passed: 39 tests, 189 assertions.

---

#### Completed Task 18: Android Navigation Foundation and Role Labels

Completed on: June 28, 2026

Implemented:
- Added an Android `AppScreen` navigation state model for role home screens and first-level child workflow screens.
- Updated Android role display labels to Requester, Maintenance Coordinator, Technician, and Admin while keeping backend role codes unchanged.
- Updated login preview role buttons to use the approved display labels without clipping long labels.
- Added role home screens with clear action buttons for each role.
- Added shared screen header behavior with child-screen Back navigation to the role home.
- Reused existing workflow panels under child screens so Task 18 stays focused on navigation foundation before the dedicated-screen splits in Tasks 19-22.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build passed.
- Manual physical-device navigation smoke test remains pending.

---

#### Completed Task 19: Requester Dedicated Screens

Completed on: June 28, 2026

Implemented:
- Added a Requester request-detail route to the Android navigation model.
- Split the Requester child experience into New Request, My Requests, Request Detail, and Feedback / Confirmation screen content.
- Kept Requester master-data and request-list loading in one shared panel state while rendering focused screens by route.
- Added request detail cards showing status, location, urgency, contact details, and description.
- Added dedicated feedback selection for completed requests only.

Verification:
```bash
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Result:
- Android unit tests passed.
- Android debug build passed.
- Manual Requester submit, track, and feedback walkthrough remains pending on a physical device.

---

### Task 1: Create project structure

Acceptance:
- Android project is created.
- Package structure follows the approved layout.

Verify:
```bash
./gradlew :app:assembleDebug
```

---

### Task 2: Build login and role-based navigation

Acceptance:
- Users can log in.
- Users are redirected to role-based dashboard.

Verify:
- Login as PIC, GESU Staff/Foreman, Maintenance Personnel, and Admin.

---

### Task 3: Build office/college and category setup

Acceptance:
- Offices and categories can be registered or loaded.
- Request form can use office and category data.

Verify:
- Submit form displays office and category options.

---

### Task 4: Build request submission

Acceptance:
- PIC can submit request with required fields.
- Request number is generated.
- Status is set to Submitted.

Verify:
- New request appears in PIC and GESU request lists.

---

### Task 5: Build request detail and status log

Acceptance:
- Request details are viewable.
- Status history is recorded.

Verify:
- Updating status creates a status log entry.

---

### Task 6: Build assessment and priority module

Acceptance:
- GESU Staff/Foreman can assess request.
- Priority can be set to Low, Normal, High, or Emergency.

Verify:
- Request moves to Assessed status and appears in queue order.

---

### Task 7: Build scheduling and assignment

Acceptance:
- GESU Staff/Foreman can assign date, time, and personnel.
- Assigned personnel can view the task.

Verify:
- Request status changes to Scheduled.

---

### Task 8: Build maintenance personnel task update

Acceptance:
- Personnel can mark request In Progress.
- Personnel can record action taken.
- Personnel can mark request Completed.

Verify:
- Completed request appears for PIC confirmation.

---

### Task 9: Build materials-used recording

Acceptance:
- Personnel can add material name, quantity, and unit.
- Materials used are saved under the request.

Verify:
- Materials used appear in request details and reports.

---

### Task 10: Build SMS notification and SMS log

Acceptance:
- SMS message is sent or logged for major events.
- SMS log stores recipient, message, event type, and status.

Verify:
- Trigger request submission, scheduling, and completion events.

---

### Task 11: Build completion confirmation and feedback

Acceptance:
- PIC can confirm completion.
- PIC can rate service and submit remarks.
- Request becomes Confirmed or Reopened.

Verify:
- Confirmed request appears in reports.

---

### Task 12: Build report module

Acceptance:
- Reports can be filtered by date, category, office, status, priority, and personnel.

Verify:
- Report results match saved request data.

---

## 22. Risks and Mitigation

| Risk | Impact | Mitigation |
|---|---|---|
| Limited time | Incomplete system | Build MVP only; defer advanced features |
| SMS gateway setup delay | SMS feature may fail | Implement SMS logs first; integrate provider after |
| Too many user roles | Development complexity | Combine GESU Staff and Foreman role for MVP |
| Full inventory complexity | Scope creep | Record materials used only |
| Network dependency | App unusable without internet | State internet requirement clearly |
| Approval workflow complexity | Delays | Treat PIC submission as office endorsement |

---

## 23. Open Questions

The following are already resolved for the MVP:

1. Android only? **Yes.**
2. Main Campus only? **Yes.**
3. Limited time? **Yes.**
4. Web dashboard? **No, future enhancement.**
5. Full inventory? **No, materials-used recording only.**
6. Offline mode? **No, future enhancement.**
7. Ordinary employees as direct app users? **No, PIC submits official request.**

Remaining questions before implementation:
1. What exact SMS gateway will be used?
2. What evaluation instrument will be used: ISO 25010, customized survey, or both?
3. Who will provide the official list of offices/colleges and personnel?

Resolved implementation decisions:
1. Backend/database: **Laravel API with MySQL.**
2. API authentication: **Laravel Sanctum bearer tokens.**
3. SMS implementation: **Log-first SMS templates before provider integration.**
4. App language: **English.**

---

## 24. Reference Basis

This specification was based on:
1. User-provided project description and approved MVP decisions.
2. BPSU Citizen’s Charter for General Services Unit procedures.
3. BPSU Building and Facilities Repair and Maintenance Plan.
4. Strategic Action Plan for Reprogramming the Custodial Services Section of BPSU Central and Main.
