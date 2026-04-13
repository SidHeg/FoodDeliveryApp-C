
```mermaid
classDiagram
direction TB

class User {
  -String userId
  -String name
  -String email
  -UserRole role
  -UserStatus status
  +User(String userId, String name, String email, UserRole role)
  +User(String userId, String name, String email, UserRole role, UserStatus status)
  +String userId()
  +String name()
  +String email()
  +UserRole role()
  +UserStatus status()
  +User withProfile(String newName, String newEmail)
  +User withStatus(UserStatus newStatus)
  +boolean equals(Object o)
  +int hashCode()
}

class UserRole {
  <<enumeration>>
  CUSTOMER
  RESTAURANT_OWNER
  DRIVER
  ADMIN
}

class UserStatus {
  <<enumeration>>
  ACTIVE
  SUSPENDED
}

class UserService {
  <<interface>>
  +User registerCustomer(String name, String email)
  +User registerUser(String name, String email, UserRole role)
  +User getUser(String userId)
  +List~User~ getAllUsers()
  +List~User~ getUsersByRole(UserRole role)
  +User updateProfile(String userId, String name, String email)
  +User suspendUser(String userId)
  +User reactivateUser(String userId)
}

class DefaultUserService {
  -UserRepository userRepository
  +DefaultUserService(UserRepository userRepository)
  +User registerCustomer(String name, String email)
  +User registerUser(String name, String email, UserRole role)
  +User getUser(String userId)
  +List~User~ getAllUsers()
  +List~User~ getUsersByRole(UserRole role)
  +User updateProfile(String userId, String name, String email)
  +User suspendUser(String userId)
  +User reactivateUser(String userId)
}

class UserRepository {
  <<interface>>
  +void save(User user)
  +Optional~User~ findById(String userId)
  +List~User~ findAll()
  +List~User~ findByRole(UserRole role)
  +Optional~User~ findByEmail(String email)
}

class InMemoryUserRepository {
  -Map~String, User~ storage
  +void save(User user)
  +Optional~User~ findById(String userId)
  +List~User~ findAll()
  +List~User~ findByRole(UserRole role)
  +Optional~User~ findByEmail(String email)
}

class IdGenerator {
  <<utility>>
  +String nextId(String prefix)
}

User --> UserRole : has
User --> UserStatus : has
DefaultUserService ..|> UserService : implements
InMemoryUserRepository ..|> UserRepository : implements
DefaultUserService --> UserRepository : uses
DefaultUserService ..> IdGenerator : generates userId
UserRepository --> User : persists
```