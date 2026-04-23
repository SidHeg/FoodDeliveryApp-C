package edu.classproject.profile;

import edu.classproject.user.DefaultUserService;
import edu.classproject.user.InMemoryUserRepository;
import edu.classproject.user.User;
import edu.classproject.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultProfileServiceAdvancedTest {

    private UserService userService;
    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
        profileService = new DefaultProfileService(new InMemoryProfileRepository(), userService);
    }

    // =========================
    // UPSERT PROFILE
    // =========================

    @Test
    void upsertProfile_shouldCreateProfile_forExistingUser() {
        User user = userService.registerCustomer("Alex", "alex@example.edu");

        UpsertProfileResponse res = profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+919876543210")
        );

        assertEquals(user.userId(), res.profile().userId());
        assertEquals("+919876543210", res.profile().phoneNumber());
        assertEquals("UPSERTED", res.status());
        assertTrue(res.profile().addresses().isEmpty());
    }

    @Test
    void upsertProfile_shouldFail_forUnknownUser() {
        assertThrows(IllegalArgumentException.class, () ->
                profileService.upsertProfile(
                        new UpsertProfileRequest("USR-404", "+919876543210")
                )
        );
    }

    @Test
    void upsertProfile_shouldFail_forInvalidPhone() {
        User user = userService.registerCustomer("Test", "t@test.com");

        assertThrows(IllegalArgumentException.class, () ->
                profileService.upsertProfile(
                        new UpsertProfileRequest(user.userId(), "bad-phone")
                )
        );
    }

    @Test
    void upsertProfile_shouldPreserveExistingAddresses() {
        User user = userService.registerCustomer("Sam", "sam@example.edu");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+911111111111")
        );

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address("Home", "Line1", "City", "State", "560001")
        ));

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+922222222222")
        );

        ProfileResponse profile = profileService.getProfile(user.userId());

        assertEquals(1, profile.profile().addresses().size());
        assertEquals("+922222222222", profile.profile().phoneNumber());
    }

    // =========================
    // ADD ADDRESS
    // =========================

    @Test
    void addAddress_shouldAllowMultipleAddresses() {
        User user = userService.registerCustomer("User", "u@test.com");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+919999999999")
        );

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address("Home", "Line1", "City", "State", "560001")
        ));

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address("Work", "Line2", "City", "State", "560002")
        ));

        ProfileResponse profile = profileService.getProfile(user.userId());

        assertEquals(2, profile.profile().addresses().size());
    }

    @Test
    void addAddress_shouldFail_whenProfileMissing() {
        User user = userService.registerCustomer("User", "u@test.com");

        assertThrows(IllegalArgumentException.class, () ->
                profileService.addAddress(new AddAddressRequest(
                        user.userId(),
                        new Address("Home", "Line1", "City", "State", "560001")
                ))
        );
    }

    @Test
    void addAddress_shouldFail_whenPostalCodeInvalid() {
        User user = userService.registerCustomer("Nina", "nina@example.edu");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+911234567890")
        );

        assertThrows(IllegalArgumentException.class, () ->
                profileService.addAddress(new AddAddressRequest(
                        user.userId(),
                        new Address("Home", "Line1", "City", "State", "##")
                ))
        );
    }

    @Test
    void addAddress_shouldFail_whenFieldsBlank() {
        User user = userService.registerCustomer("Ira", "ira@example.edu");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+911111111111")
        );

        assertThrows(IllegalArgumentException.class, () ->
                profileService.addAddress(new AddAddressRequest(
                        user.userId(),
                        new Address(" ", "Line1", "City", "State", "560001")
                ))
        );
    }

    @Test
    void addAddress_shouldTrimFields() {
        User user = userService.registerCustomer("Trim", "t@test.com");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+919999999999")
        );

        profileService.addAddress(new AddAddressRequest(
                user.userId(),
                new Address(" Home ", " Line1 ", " City ", " State ", " 560001 ")
        ));

        Address addr = profileService.getProfile(user.userId())
                .profile().addresses().get(0);

        assertEquals("Home", addr.label());
        assertEquals("Line1", addr.line1());
        assertEquals("City", addr.city());
    }

    // =========================
    // GET PROFILE
    // =========================

    @Test
    void getProfile_shouldReturnProfile_whenExists() {
        User user = userService.registerCustomer("Mia", "mia@example.edu");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+919999999999")
        );

        ProfileResponse profile = profileService.getProfile(user.userId());

        assertEquals(user.userId(), profile.profile().userId());
    }

    @Test
    void getProfile_shouldFail_whenProfileMissing() {
        User user = userService.registerCustomer("Mia", "mia@example.edu");

        assertThrows(IllegalArgumentException.class, () ->
                profileService.getProfile(user.userId())
        );
    }

    // =========================
    // IMMUTABILITY
    // =========================

    @Test
    void addresses_shouldBeImmutable() {
        User user = userService.registerCustomer("Imm", "i@test.com");

        profileService.upsertProfile(
                new UpsertProfileRequest(user.userId(), "+911111111111")
        );

        CustomerProfile profile = profileService.getProfile(user.userId()).profile();

        assertThrows(UnsupportedOperationException.class, () ->
                profile.addresses().add(
                        new Address("Home", "Line", "City", "State", "560001")
                )
        );
    }
}