package edu.classproject.profile;

import edu.classproject.user.DefaultUserService;
import edu.classproject.user.InMemoryUserRepository;
import edu.classproject.user.User;
import edu.classproject.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultProfileServiceTest {
    private UserService userService;
    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
        profileService = new DefaultProfileService(new InMemoryProfileRepository(), userService);
    }

    @Test
    void upsertProfile_shouldSucceed_forExistingUser() {
        User user = userService.registerCustomer("Alex", "alex@example.edu");

        UpsertProfileResponse response = profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+919876543210")
        );

        assertEquals(user.userId(), response.profile().userId());
        assertEquals("+919876543210", response.profile().phoneNumber());
        assertEquals("UPSERTED", response.status());
    }

    @Test
    void upsertProfile_shouldFail_forUnknownUser() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> profileService.upsertProfile(new UpsertProfileRequest("USR-404", "+919876543210"))
        );

        assertEquals(true, ex.getMessage().contains("User not found"));
    }

    @Test
    void addAddress_shouldSupportAtLeastTwoAddresses_perUser() {
        User user = userService.registerCustomer("Sam", "sam@example.edu");
        profileService.upsertProfile(new UpsertProfileRequest(user.userId(), "+919999999999"));

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address("Home", "12 Main St", "Bangalore", "KA", "560001")
        ));

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address("Work", "45 Tech Park", "Bangalore", "KA", "560103")
        ));

        ProfileResponse profile = profileService.getProfile(user.userId());
        assertEquals(2, profile.profile().addresses().size());
    }

    @Test
    void addAddress_shouldFail_whenPostalCodeIsInvalid() {
        User user = userService.registerCustomer("Nina", "nina@example.edu");
        profileService.upsertProfile(new UpsertProfileRequest(user.userId(), "+911234567890"));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> profileService.addAddress(new AddAddressRequest(
                        user.userId(),
                        new Address("Home", "12 Main St", "Bangalore", "KA", "##")
                ))
        );

        assertEquals("Invalid postal code format", ex.getMessage());
    }

    @Test
    void addAddress_shouldFail_whenAddressFieldsBlank() {
        User user = userService.registerCustomer("Ira", "ira@example.edu");
        profileService.upsertProfile(new UpsertProfileRequest(user.userId(), "+911111111111"));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> profileService.addAddress(new AddAddressRequest(
                        user.userId(),
                        new Address(" ", "12 Main St", "Bangalore", "KA", "560001")
                ))
        );

        assertEquals("Address label is required", ex.getMessage());
    }

    @Test
    void getProfile_shouldFail_whenProfileMissing() {
        User user = userService.registerCustomer("Mia", "mia@example.edu");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> profileService.getProfile(user.userId())
        );

        assertEquals(true, ex.getMessage().contains("Profile not found"));
    }
}
