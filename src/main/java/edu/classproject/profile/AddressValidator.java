package edu.classproject.profile;

import java.util.regex.Pattern;

public final class AddressValidator {
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9\\- ]{2,9}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    private AddressValidator() {
    }

    public static void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (!PHONE_PATTERN.matcher(phoneNumber.trim()).matches()) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
    }

    public static void validate(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Address is required");
        }
        validateRequired("Address label", address.label());
        validateRequired("Address line1", address.line1());
        validateRequired("Address city", address.city());
        validateRequired("Address state", address.state());
        validateRequired("Address postalCode", address.postalCode());
        if (!POSTAL_CODE_PATTERN.matcher(address.postalCode().trim()).matches()) {
            throw new IllegalArgumentException("Invalid postal code format");
        }
    }

    private static void validateRequired(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}