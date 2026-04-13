# User Module Synopsis

## Purpose
The `edu.classproject.user` module manages user identity and role lifecycle for the food delivery platform. It provides registration, retrieval, profile updates, and status transitions while keeping storage concerns behind repository interfaces.

## Scope
- User onboarding for roles like customer, restaurant owner, and driver.
- User lookup by id, role, and email.
- Profile maintenance (name and email updates).
- Status management (active and suspended states).

## Key Components
- `User`: immutable domain entity representing identity, role, and status.
- `UserRole`, `UserStatus`: enums defining role and lifecycle state.
- `UserService`: public contract for user-related operations.
- `DefaultUserService`: business logic implementation for validation and orchestration.
- `UserRepository`: persistence abstraction for user records.
- `InMemoryUserRepository`: in-memory repository implementation used in this project.

## Behavior Highlights
- Enforces unique email registration.
- Generates stable prefixed ids through shared id generation utilities.
- Keeps business rules in service layer and data access in repositories.

## Dependencies
- Internal dependency on common utilities such as id generation.
- No mandatory runtime dependency on external modules; this module serves as a foundational dependency for modules like auth and profile.

## Artifacts
- Class diagram: `USER_CLASS_DIAGRAM.md`
