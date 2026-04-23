package edu.classproject.profile;

import edu.classproject.user.UserService;

import java.util.ArrayList;
import java.util.List;

public class DefaultProfileService implements ProfileService {
    private final ProfileRepository profileRepository;
    private final UserService userService;

    public DefaultProfileService(ProfileRepository profileRepository, UserService userService) {
        this.profileRepository = profileRepository;
        this.userService = userService;
    }

    @Override
    public UpsertProfileResponse upsertProfile(UpsertProfileRequest request) {
        validateUserId(request.userId());
        AddressValidator.validatePhoneNumber(request.phoneNumber());

       userService.getUser(request.userId()); // Validate user exists throws an exception if not found

        List<Address> existingAddresses = profileRepository.findByUserId(request.userId())
                .map(CustomerProfile::addresses)
                .orElse(List.of());

        CustomerProfile profile = new CustomerProfile(  
                request.userId(),
                request.phoneNumber().trim(),
                existingAddresses
        );
        profileRepository.save(profile);
        return new UpsertProfileResponse(profile, "UPSERTED");
    }

    @Override
    public AddAddressResponse addAddress(AddAddressRequest request) {
        validateUserId(request.userId());
        AddressValidator.validate(request.address());

        userService.getUser(request.userId());

        CustomerProfile existingProfile = profileRepository.findByUserId(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("Profile not found for user: " + request.userId()));

        List<Address> addresses = new ArrayList<>(existingProfile.addresses());
        addresses.add(normalizeAddress(request.address()));

        CustomerProfile updatedProfile = new CustomerProfile(
                existingProfile.userId(),
                existingProfile.phoneNumber(),
                List.copyOf(addresses)
        );
        profileRepository.save(updatedProfile);
        return new AddAddressResponse(updatedProfile, "ADDRESS_ADDED");
    }

    @Override
    public ProfileResponse getProfile(String userId) {
        validateUserId(userId);
        return new ProfileResponse(
                profileRepository.findByUserId(userId)
                        .orElseThrow(() -> new IllegalArgumentException("Profile not found for user: " + userId))
        );
    }

    private static Address normalizeAddress(Address address) {
        return new Address(
                address.label().trim(),
                address.line1().trim(),
                address.city().trim(),
                address.state().trim(),
                address.postalCode().trim()
        );
    }

    private static void validateUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }
    }
}