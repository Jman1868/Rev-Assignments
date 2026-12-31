# Student Management API Specification

Student fields:
- id: Long, automatically generated
- name: String
- age: Integer
- email: String

Endpoints:
- POST /students
- GET /students
- GET /students/{id}
- DELETE /students/{id}

Business rules:
- RULE-001: name is mandatory and must contain 3-30 characters.
- RULE-002: age must be between 18 and 60, inclusive.
- RULE-003: email is mandatory and must contain a valid email address.
- RULE-004: duplicate email addresses are not allowed, case-insensitively.
- RULE-005: student ID is automatically generated and unique.
- RULE-006: missing GET or DELETE IDs return HTTP 404.
- RULE-007: rejected requests do not change existing student records.

HTTP status codes:
- 201 creation
- 200 retrieval
- 204 deletion
- 400 invalid input
- 404 missing student
- 409 duplicate email
