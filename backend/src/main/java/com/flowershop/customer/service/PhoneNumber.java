package com.flowershop.customer.service;

import com.flowershop.common.ApiException;

/** Cambodian phone numbers, always saved in one form. */
public final class PhoneNumber {
    private PhoneNumber() {}

    /** "012 345 678" and "+855 12 345 678" both become "+85512345678". */
    public static String standardize(String input) {
        String digits = localDigits(input);
        if (digits.length() < 8 || digits.length() > 9)
            throw ApiException.badRequest("INVALID_PHONE", "លេខទូរស័ព្ទមិនត្រឹមត្រូវ");
        return "+855" + digits;
    }

    /** The digits to search for, without 0 or 855 at the start. Empty if there are no digits. */
    public static String localDigits(String input) {
        String digits = input.replaceAll("[^0-9]", "");
        if (digits.startsWith("855")) digits = digits.substring(3);
        if (digits.startsWith("0")) digits = digits.substring(1);
        return digits;
    }
}
