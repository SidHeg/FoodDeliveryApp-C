package edu.classproject.profile;

public interface ProfileService {
    UpsertProfileResponse upsertProfile(UpsertProfileRequest request);

    AddAddressResponse addAddress(AddAddressRequest request);

    ProfileResponse getProfile(String userId);
}
