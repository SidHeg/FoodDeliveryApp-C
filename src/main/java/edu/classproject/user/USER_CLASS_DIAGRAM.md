# User Module Class Diagram (Current Implementation)

```mermaid
classDiagram
direction TB

class User {
  -String userId
  -String name
  -String email
  -UserRole role
  +User(String userId, String name, String email, UserRole role)
  +String userId()
  +String name()
  +String email()
  +UserRole role()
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

class UserService {
  <<interface>>
  +User registerCustomer(String name, String email)
  +User registerUser(String name, String email, UserRole role)
  +User getUser(String userId)
  +List~User~ getAllUsers()
}

class DefaultUserService {
  -UserRepository userRepository
  +DefaultUserService(UserRepository userRepository)
  +User registerCustomer(String name, String email)
  +User registerUser(String name, String email, UserRole role)
  +User getUser(String userId)
  +List~User~ getAllUsers()
}

class UserRepository {
  <<interface>>
  +void save(User user)
  +Optional~User~ findById(String userId)
  +List~User~ findAll()
  +Optional~User~ findByEmail(String email)
}

class InMemoryUserRepository {
  -Map~String, User~ storage
  +void save(User user)
  +Optional~User~ findById(String userId)
  +List~User~ findAll()
  +Optional~User~ findByEmail(String email)
}

class IdGenerator {
  <<utility>>
  +String nextId(String prefix)
}

User --> UserRole : has
DefaultUserService ..|> UserService : implements
InMemoryUserRepository ..|> UserRepository : implements
DefaultUserService --> UserRepository : uses
DefaultUserService ..> IdGenerator : generates userId
UserRepository --> User : persists
```