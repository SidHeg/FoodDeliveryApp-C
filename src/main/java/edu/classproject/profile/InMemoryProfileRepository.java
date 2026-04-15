package edu.classproject.profile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryProfileRepository implements ProfileRepository {
    private final Map<String, CustomerProfile> storage = new HashMap<>();

    @Override
    public void save(CustomerProfile profile) {
        storage.put(profile.userId(), profile);
    }

    @Override
    public Optional<CustomerProfile> findByUserId(String userId) {
        return Optional.ofNullable(storage.get(userId));
    }
}
