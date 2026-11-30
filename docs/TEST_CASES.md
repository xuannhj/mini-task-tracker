# 🧪 Test Cases & Testing Strategy

**Project:** Mini Task & Issue Tracker  
**Scope:** Backend RESTful APIs (`/api/tasks`) & Business Logic (`TaskService`)  
**Techniques Applied:** Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Positive & Negative Testing

---

## 1. Testing Pyramid Coverage

| Layer | Tool / Framework | What is Verified | Location |
| :--- | :--- | :--- | :--- |
| **Service Unit Tests** | JUnit 5 (`@SpringBootTest`, H2 In-Memory) | Business logic, default state (`TODO`), status filtering, state transitions, deletion verification, and `404 ResourceNotFoundException` (`assertThrows`). | [TaskServiceTest.java](../backend/src/test/java/com/xuannhj/tasktracker/service/TaskServiceTest.java) |
| **API Integration Tests** | Postman Collection v2.1 (Automated Scripts) | End-to-end HTTP contracts, `@Valid` Bean Validation (`400 Bad Request`), `404 Not Found`, response schemas, and status codes (`200`, `201`, `204`, `400`, `404`). | [postman_collection.json](./postman_collection.json) |

---

## 2. Black-Box Test Design for `TaskRequest.title`

Validation rules in `TaskRequest.java`:
- `@NotBlank(message = "Tiêu đề công việc không được để trống")`
- `@Size(min = 3, max = 150, message = "Tiêu đề phải có độ dài từ 3 đến 150 kí tự")`

### 2.1 Equivalence Partitioning (EP)

| Partition ID | Input Domain (`title`) | Validity | Representative Input | Expected HTTP Status |
| :--- | :--- | :--- | :--- | :--- |
| **EP-1** | Empty or whitespace-only | Invalid | `""`, `"   "` | `400 Bad Request` |
| **EP-2** | Length `< 3` characters (`1..2`) | Invalid | `"AB"` | `400 Bad Request` |
| **EP-3** | Length `3..150` characters | **Valid** | `"Implement Postman API tests"` | `201 Created` |
| **EP-4** | Length `> 150` characters | Invalid | String of `151` characters | `400 Bad Request` |

### 2.2 Boundary Value Analysis (BVA)

| Boundary Point | Length | Input Sample | Expected HTTP Status | Mapped Test Case |
| :--- | :---: | :--- | :--- | :--- |
| `min - 1` | `2` | `"AB"` | `400 Bad Request` | `TC-05` |
| `min` | `3` | `"ABC"` | `201 Created` | `TC-06` |
| `max` | `150` | 150-character string | `201 Created` | `TC-07` |
| `max + 1` | `151` | 151-character string | `400 Bad Request` | `TC-08` |

---

## 3. Automated API Test Cases (Postman Collection)

Import [docs/postman_collection.json](./postman_collection.json) into Postman and run via **Collection Runner** while Backend is running at `http://localhost:6971`.

### 3.1 Create & Validation (EP & BVA)

| Test ID | Test Case Name | Method & Endpoint | Type / Technique | Request Body | Expected Status | Expected Result |
| :--- | :--- | :--- | :--- | :--- | :---: | :--- |
| **TC-01** | Create task with valid data | `POST /api/tasks` | Positive / EP-3 | `{"title":"Implement Postman API tests","description":"Verify status codes","priority":"HIGH"}` | `201 Created` | Returns created task with auto-generated `id`, `status: "TODO"`, `priority: "HIGH"`, non-null `createdAt`. Saves `taskId`. |
| **TC-02** | Create task without priority (default fallback) | `POST /api/tasks` | Positive | `{"title":"Check default priority"}` | `201 Created` | Backend defaults `priority` to `"MEDIUM"` and `status` to `"TODO"`. |
| **TC-03** | Create task with empty title | `POST /api/tasks` | Negative / EP-1 | `{"title":"","priority":"LOW"}` | `400 Bad Request` | Returns `ErrorResponse` JSON with `status: 400` and validation message. |
| **TC-04** | Create task with whitespace-only title | `POST /api/tasks` | Negative / EP-1 | `{"title":"   ","priority":"LOW"}` | `400 Bad Request` | Rejected by `@NotBlank`; returns `status: 400` and non-empty `error`. |
| **TC-05** | Create task with 2-char title (`min - 1`) | `POST /api/tasks` | Negative / BVA | `{"title":"AB","priority":"MEDIUM"}` | `400 Bad Request` | Rejected by `@Size(min=3)`; returns `status: 400`. |
| **TC-06** | Create task with 3-char title (`min`) | `POST /api/tasks` | Positive / BVA | `{"title":"ABC","priority":"MEDIUM"}` | `201 Created` | Accepted at lower boundary; returns `id` and `title: "ABC"`. |
| **TC-07** | Create task with 150-char title (`max`) | `POST /api/tasks` | Positive / BVA | `{"title":"<150 chars>","priority":"LOW"}` | `201 Created` | Accepted at upper boundary; returns created task with 150-char `title`. |
| **TC-08** | Create task with 151-char title (`max + 1`) | `POST /api/tasks` | Negative / BVA | `{"title":"<151 chars>","priority":"LOW"}` | `400 Bad Request` | Rejected by `@Size(max=150)`; returns `status: 400`. |

### 3.2 Read & Filter Tasks

| Test ID | Test Case Name | Method & Endpoint | Type | Expected Status | Expected Result |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **TC-09** | Get all tasks | `GET /api/tasks` | Positive | `200 OK` | Returns JSON array containing previously created tasks (`length >= 1`). |
| **TC-10** | Filter tasks by status `TODO` | `GET /api/tasks?status=TODO` | Positive | `200 OK` | Returns JSON array where every item has `status === "TODO"`. |
| **TC-11** | Get task details by valid ID | `GET /api/tasks/{{taskId}}` | Positive | `200 OK` | Returns task matching `id === taskId` and expected `title`. |
| **TC-12** | Get task by non-existent ID | `GET /api/tasks/999999` | Negative | `404 Not Found` | Returns `ErrorResponse` JSON with `status: 404` and `error` mentioning `999999`. |

### 3.3 Update & Delete Tasks

| Test ID | Test Case Name | Method & Endpoint | Type | Expected Status | Expected Result |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **TC-13** | Update task status (`TODO` -> `IN_PROGRESS`) | `PUT /api/tasks/{{taskId}}/status?status=IN_PROGRESS` | Positive | `200 OK` | Returns updated task with `status: "IN_PROGRESS"` and unchanged `id`. |
| **TC-14** | Update status of non-existent task | `PUT /api/tasks/999999/status?status=DONE` | Negative | `404 Not Found` | Returns `ErrorResponse` JSON with `status: 404`. |
| **TC-15** | Delete existing task | `DELETE /api/tasks/{{taskId}}` | Positive | `204 No Content` | Task is permanently removed from H2 database; empty response body. |
| **TC-16** | Delete non-existent task | `DELETE /api/tasks/999999` | Negative | `404 Not Found` | Returns `ErrorResponse` JSON with `status: 404`. |

---

## 4. JUnit 5 Service Unit Test Summary (`TaskServiceTest`)

Run via `cd backend && ./mvnw test` (or `.\mvnw.cmd test` on Windows):

| # | Test Method | Path | Verification |
| :---: | :--- | :--- | :--- |
| 1 | `taskCreateTask_Success` | Positive | Auto-generated ID, `createdAt`, default `Status.TODO`, requested `Priority.HIGH`. |
| 2 | `testGetAllTasks_ByStatus_ReturnsMatchingTasks` | Positive | Mixed dataset (2 `TODO` + 1 `DONE`); filter `TODO` returns strictly 2 `TODO` tasks. |
| 3 | `testUpdateTaskStatus_Success` | Positive | Updates `TODO` to `IN_PROGRESS` while preserving ID and title. |
| 4 | `testDeleteTask_Success` | Positive | Deletes task and independently confirms `taskRepository.findById(id).isEmpty()`. |
| 5 | `testGetTaskById_NotFound_ThrowsException` | Negative | Non-existent ID `999L` throws `ResourceNotFoundException`. |
| 6 | `testUpdateTaskStatus_NotFound_ThrowsException` | Negative | Updating ID `999L` throws `ResourceNotFoundException`. |
| 7 | `testDeleteTask_NotFound_ThrowsException` | Negative | Deleting ID `999L` throws `ResourceNotFoundException`. |
