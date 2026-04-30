package com.ecommerce.shared.util;

import java.text.Normalizer;
import java.util.Locale;

public final class SlugUtil {
    private SlugUtil() {
    }

    public static String slugify(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
                .replaceAll("[\\u064B-\\u065F\\u0670]", "")
                .toLowerCase(Locale.ROOT)
                .trim();

        String slug = normalized
                .replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}]+", "-")
                .replaceAll("(^-|-$)", "");

        return slug.replaceAll("-{2,}", "-");
    }
}
