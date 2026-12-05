package com.househunt.service.hh;

import org.springframework.stereotype.Component;

@Component
public class PhoneUtils {

    public String normalizeToE164(String phone) {
        if (phone == null || phone.isBlank()) return null;
        String cleaned = phone.replaceAll("[^0-9]", "");

        if (cleaned.startsWith("234") && cleaned.length() == 14) {
            return "+" + cleaned;
        }
        if (cleaned.startsWith("0") && cleaned.length() == 11) {
            return "+234" + cleaned.substring(1);
        }
        if (cleaned.startsWith("234") && cleaned.length() == 13) {
            return "+" + cleaned;
        }
        if (!cleaned.startsWith("+") && cleaned.length() >= 10) {
            return "+" + cleaned;
        }
        return phone;
    }

    public boolean isValidNgPhoneNumber(String phone) {
        if (phone == null) return false;
        String normalized = normalizeToE164(phone);
        if (normalized == null) return false;
        return normalized.matches("^\\+234(70[1-9]|80[0-9]|81[0-9]|90[0-9]|802|803|805|808|809|813|814|816|903|905|906|907|908|909|809)\\d{7}$")
                || normalized.matches("^\\+234\\d{10}$");
    }
}
