package com.uidai.risk.util;

public class AadhaarMasker {
    public static String mask(String aadhaar) {
        if (aadhaar == null) return null;
        String digits = aadhaar.replaceAll("\\D", "");
        if (digits.length() != 12) {
            throw new IllegalArgumentException("Aadhaar must be 12 digits");
        }
        return "XXXX-XXXX-" + digits.substring(8);
    }
}