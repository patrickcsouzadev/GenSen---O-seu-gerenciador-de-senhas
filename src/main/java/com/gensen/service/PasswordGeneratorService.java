package com.gensen.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;

@Service
public class PasswordGeneratorService {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String NUMBERS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();

    public String generatePassword(int length, boolean includeUppercase,
                                   boolean includeLowercase, boolean includeNumbers,
                                   boolean includeSymbols) {

        StringBuilder charset = new StringBuilder();
        StringBuilder password = new StringBuilder();

        if (includeUppercase) charset.append(UPPERCASE);
        if (includeLowercase) charset.append(LOWERCASE);
        if (includeNumbers) charset.append(NUMBERS);
        if (includeSymbols) charset.append(SYMBOLS);

        if (charset.length() == 0) {
            charset.append(LOWERCASE);
        }

        if (includeUppercase) password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        if (includeLowercase) password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        if (includeNumbers) password.append(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        if (includeSymbols) password.append(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));

        for (int i = password.length(); i < length; i++) {
            password.append(charset.charAt(random.nextInt(charset.length())));
        }

        return shuffleString(password.toString());
    }

    public String generateStrongPassword() {
        return generatePassword(16, true, true, true, true);
    }

    private String shuffleString(String string) {
        char[] chars = string.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int randomIndex = random.nextInt(chars.length);
            char temp = chars[i];
            chars[i] = chars[randomIndex];
            chars[randomIndex] = temp;
        }
        return new String(chars);
    }
}