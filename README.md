# 🏥 Hospital Management System

## 📌 Overview
The **Hospital Management System** is a secure RESTful backend built with **Spring Boot** to manage hospital operations including patients, doctors, pharmacies, and administrators.  
It implements **role-based access control**, **secure messaging (doctor–patient only)**, and **CRUD features** for hospital workflows.

---

## 👥 Roles
- **Admin** → Manage all accounts (doctor, patient, pharmacy).
- **Doctor** → Manage patients, assign prescriptions, message patients.
- **Patient** → Register, book appointments, message doctor, buy medicines.
- **Pharmacy** → Manage medicine inventory.

---

## ✨ Features
- 🔑 JWT-based authentication & authorization
- 📅 Appointment booking & management
- 💊 Prescription and medicine management
- 💬 Secure doctor–patient messaging (non real-time)
- 🧾 Medicine orders & pharmacy stock control
- ⚙️ Role-based access restrictions

---

## 🛠 Tech Stack
- **Backend**: Spring Boot (Web, JPA, Security, Validation, Lombok)
- **Database**: MySQL (H2 for tests)
- **Auth**: Spring Security + JWT
- **Build**: Maven
- **Testing**: JUnit 5 + Mockito

---

## 📂 Project Structure
```
Hospital-System/
│── ERD/                     # ERD diagram
│── logs/                    # Application logs
│── src/
│   ├── main/
│   │   ├── java/com/example/Hospital_System/
│   │   │   ├── config/        # SecurityConfig (Spring Security configuration)
│   │   │   ├── controller/    # REST Controllers
│   │   │   ├── dto/           # Data Transfer Objects
│   │   │   ├── exception/     # Custom exceptions
│   │   │   ├── mapper/        # Entity <-> DTO mappers
│   │   │   ├── model/         # JPA Entities
│   │   │   ├── repository/    # Spring Data JPA Repositories
│   │   │   ├── response/      # Response wrappers (e.g., ErrorResponse)
│   │   │   ├── security/      # JWT filters, utils
│   │   │   ├── service/       # Business logic services
│   │   │   └── HospitalSystemApplication.java
│   │   └── resources/         # application.properties & configs
│   └── test/                  # Unit & Integration tests
│── pom.xml                    # Maven dependencies
```

---

## 📌 API Endpoints

### 🔑 Authentication
- `POST /auth/register` → Register new user
- `POST /auth/login` → Login & receive JWT

### 👨‍⚕️ Doctor
- `GET /doctors/{doctorId}/patients` → View all doctor patients
- `POST /doctor/prescriptions` → Assign prescription
- `POST /doctors/appointments/follow-up` → Add follow up notes
- `GET /doctors/{doctorId}/patients/{patientId}/history` → View patient history with that doctor

### 🧑‍🤝‍🧑 Patient
- `POST /patient/doctors/schedules` → get Available Doctor Schedules
- `POST /patient/medicines` → get Available Medicines

### 💊 Pharmacy
- `POST /pharmacy/pharmacy{Id}/medicines` → Add medicine
- `GET /pharmacy/pharmacy{Id}/medicines` → List medicines
- `GET /pharmacy/pharmacy{Id}/medicines/medicine{Id}` → get medicine by id
- `Put /pharmacy/pharmacy{Id}/medicines/medicine{Id}` → update medicine by id
- `Patch /pharmacy/pharmacy{Id}/medicines/medicine{Id}/stock` → update medicine stock by id
- `Delete /pharmacy/pharmacy{Id}/medicines/medicine{Id}` → delete medicine by id
### 💬 Messaging
- `POST /messages` → Send message (doctor ↔ patient only)
- `GET /messages/conversation?userAId=1&userBId=2` → Get conversation

### 📅 Appointments
- `POST /appointments` → Book a new appointment
- `GET /appointments?doctorId={doctorId}&start={startDateTime}&end={endDateTime}`→ List a doctor’s appointments in a given time window
- `PATCH /appointments/{appointmentId}/cancel` → Cancel an existing appointment

---

## Objectives for testing work
- Apply unit, integration and controller tests (JUnit 5 + Spring Test) to validate business logic and endpoints.
- Measure test coverage using JaCoCo.
- Perform API-level functional testing using Postman collections.

---

## What was tested
- Unit tests (JUnit 5):
  - Services: AuthService, OrderService, MedicineService, MessageService, AppointmentService, AdminService, DoctorService.
  - Mappers: AppointmentMapper, OrderMapper, PrescriptionMapper, MessageMapper.
  - DTO validation tests.
  - Files: src/test/java/com/example/Hospital_System/service/* and mapper/*

- Integration tests (@SpringBootTest with test DB):
  - Controller integration tests for Appointment, Doctor, Medicine, Order, Patient, Prescription.
  - Repository integration tests for Appointment, Order, Patient, Prescription.
  - Files: src/test/java/com/example/Hospital_System/integration/*

- Controller tests (MockMvc): validation, request/response mapping.
  - Files: src/test/java/com/example/Hospital_System/controller/*ControllerTest.java

- API testing (Postman):
  - End-to-end flows: register/login, add medicines, place orders, create appointments, send messages, create prescriptions.
  - Collection and environment files included under /postman

- Coverage:
  - JaCoCo report generated to measure line/branch coverage (target/site/jacoco/index.html).

---

## How to reproduce tests (commands, Linux)
From project root:

- Run all unit + integration tests:
  ./mvnw clean test

- Run specific test:
  ./mvnw -Dtest=OrderServiceTest test

- Build package:
  ./mvnw clean package

- Generate JaCoCo report:
  ./mvnw test jacoco:report
  Open: target/site/jacoco/index.html
  (Linux open command) xdg-open target/site/jacoco/index.html

- Run Postman collection locally:
  - Import postman/HospitalSystem.postman_collection.json into Postman GUI and run.
  
---

## Test case design & strategies used
- Unit tests: control flow and boundary value checks for service methods (CFG-style coverage for complex methods).
- Integration tests: end-to-end scenarios (API → service → repository); focused on functionality and state transitions.
- DTO validation tests: input validation and negative test cases.
- API tests (Postman): workflow tests combining multiple endpoints (register→login→create resources→verify).
- Coverage measurement: JaCoCo to measure line/branch coverage; aim to cover core business logic.
- Fault detection: added assertions and negative tests for missing resources (e.g., missing medicine ids).

---

## Test results (where to find)
- JUnit raw reports: target/surefire-reports/*.txt and *.xml
- Compiled test classes: target/test-classes/
- JaCoCo HTML report: target/site/jacoco/index.html

Short results summary:
- Total tests run: 123
- Failures: 0

---

## Use of AI / LLM tools
AI tools used during development and testing:
- GitHub Copilot — used for code generation, completion and boilerplate generation may include code from freely accessible resources.
- GPT-5 mini (LLM assistance) — used to generate test-case ideas, debug guidance, README drafting and suggested code patches.

---

