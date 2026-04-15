# Team 3 Proposed Solution: Customer Profile and Address Book

## Requirements to Satisfy
- Profile upsert must work for existing users only.
- At least 2 addresses per user must be supported.
- Address validation rules must be documented and tested.
- Module must pass `mvn test`, expose clear API contracts, and include one demo scenario.

## Proposed Implementation
- Implement `DefaultProfileService` in `edu.classproject.profile`.
- Add `ProfileRepository` interface and `InMemoryProfileRepository` implementation.
- Keep dependency one-way to `UserService` for existing-user checks before upsert or address operations.
- Introduce contract types for clarity and extensibility:
  - `UpsertProfileRequest` / `UpsertProfileResponse`
  - `AddAddressRequest` / `AddAddressResponse`
  - `ProfileResponse`
- Add `AddressValidator` utility for centralized validation logic.

## Functional Behavior
- `upsertProfile`: creates/updates profile only if `userId` exists in user module.
- `addAddress`: appends addresses to profile and supports 2+ addresses naturally.
- `getProfile`: returns profile for valid user/profile records and clear not-found behavior otherwise.

## Validation Rules (Documented + Tested)
- `label`, `line1`, `city`, `state`, `postalCode` must be non-blank.
- `postalCode` must match `^[A-Za-z0-9][A-Za-z0-9\- ]{2,9}$`.
- `phoneNumber` must match `^\+?[0-9]{10,15}$`.

## Test and Demo Plan
- Unit tests:
  - Upsert success for existing user.
  - Upsert failure for unknown user.
  - Add two valid addresses successfully.
  - Add address failure for invalid postal code.
  - Add address failure for blank mandatory fields.
- Demo scenario:
  - Register user -> upsert profile -> add Home + Work address -> fetch profile summary.

## Proposed Class Diagram
```mermaid
classDiagram
    direction LR

    class UserService {
      <<interface>>
      +registerCustomer(name, email) User
      +getUser(userId) User
      +getAllUsers() List~User~
    }

    class User {
      +userId() String
      +name() String
      +email() String
      +role() UserRole
    }

    class ProfileService {
      <<interface>>
      +upsertProfile(request) UpsertProfileResponse
      +addAddress(request) AddAddressResponse
      +getProfile(userId) ProfileResponse
    }

    class DefaultProfileService {
      -userService UserService
      -profileRepository ProfileRepository
      +upsertProfile(request) UpsertProfileResponse
      +addAddress(request) AddAddressResponse
      +getProfile(userId) ProfileResponse
    }

    class ProfileRepository {
      <<interface>>
      +save(profile) void
      +findByUserId(userId) Optional~CustomerProfile~
    }

    class InMemoryProfileRepository {
      -storage Map~String, CustomerProfile~
      +save(profile) void
      +findByUserId(userId) Optional~CustomerProfile~
    }

    class CustomerProfile {
      +userId String
      +phoneNumber String
      +addresses List~Address~
    }

    class Address {
      +label String
      +line1 String
      +city String
      +state String
      +postalCode String
    }

    class UpsertProfileRequest {
      +userId String
      +phoneNumber String
    }

    class UpsertProfileResponse {
      +profile CustomerProfile
      +status String
    }

    class AddAddressRequest {
      +userId String
      +address Address
    }

    class AddAddressResponse {
      +profile CustomerProfile
      +status String
    }

    class ProfileResponse {
      +profile CustomerProfile
    }

    class AddressValidator {
      <<utility>>
      +validate(address) void
    }

    ProfileService <|.. DefaultProfileService
    ProfileRepository <|.. InMemoryProfileRepository
    DefaultProfileService --> ProfileRepository
    DefaultProfileService --> UserService
    DefaultProfileService --> AddressValidator
    CustomerProfile "1" *-- "0..*" Address
    UserService --> User
```
