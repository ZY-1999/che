package com.rika.che.utils;

import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.regex.Pattern;

public final class Strings2 {

    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("^[\\s\\u00A0\\u0020\\u3000\\u200B]+|[\\s\\u00A0\\u0020\\u3000\\u200B]+$");
    private static final Pattern ALL_WHITESPACE_PATTERN = Pattern.compile("[\\s\\u00A0\\u0020\\u3000\\u200B]+");

    private Strings2() {
    }

    public static boolean isBlank(@Nullable String str) {
        if (str == null) return true;
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) return false;
        }
        return true;
    }

    public static boolean isNotBlank(@Nullable String str) {
        return !isBlank(str);
    }

    public static int countWhitespace(@Nullable String text) {
        if (isBlank(text)) return 0;
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static int countNonWhitespace(@Nullable String text) {
        if (text == null) return 0;
        return text.length() - countWhitespace(text);
    }

    @Nullable
    public static String secureForPrint(@Nullable String text) {
        return text == null ? null : "*".repeat(text.length());
    }

    @Nullable
    public static String htmlEscape(@Nullable String html) {
        if (isBlank(html)) return null;
        StringBuilder sb = new StringBuilder(html.length());
        for (int i = 0; i < html.length(); i++) {
            char c = html.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    @Nullable
    public static String trim(@Nullable String s) {
        if (s == null) return null;
        if (isBlank(s)) return "";
        return WHITESPACE_PATTERN.matcher(s).replaceAll("");
    }

    @Nullable
    public static String trimAll(@Nullable String s) {
        if (s == null) return null;
        if (isBlank(s)) return "";
        return ALL_WHITESPACE_PATTERN.matcher(s).replaceAll("");
    }

    public static int countWords(@Nullable String str) {
        if (isBlank(str)) return 0;
        int length = 0;
        for (int i = 0; i < str.length(); i++) {
            int codePoint = Character.codePointAt(str, i);
            if (codePoint >= 0 && codePoint <= 255) {
                length++;
            } else {
                length += 2;
            }
        }
        return length;
    }

    public static List<String> splitToList(@Nullable String list) {
        return splitToList(list, ",");
    }

    public static Set<String> splitToSet(@Nullable String list) {
        return new LinkedHashSet<>(splitToList(list));
    }

    public static List<String> splitToList(@Nullable String list, String separator) {
        if (isBlank(list)) return new ArrayList<>();
        List<String> result = new ArrayList<>();
        for (String part : list.split(Pattern.quote(separator))) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    public static Set<String> splitToSet(@Nullable String list, String separator) {
        return new LinkedHashSet<>(splitToList(list, separator));
    }

    public static String format(String template, Object... args) {
        return String.format(template.replaceAll("\\{}", "%s"), args);
    }

    @Nullable
    public static String camelToUnderscore(@Nullable String str) {
        if (str == null || str.isEmpty()) return str;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) sb.append('_');
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Nullable
    public static String underscoreToCamel(@Nullable String str) {
        if (str == null || str.isEmpty()) return str;
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = false;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '_') {
                nextUpper = true;
            } else {
                if (nextUpper) {
                    sb.append(Character.toUpperCase(c));
                    nextUpper = false;
                } else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    @Nullable
    public static String blur(@Nullable String src) {
        if (isBlank(src)) return src;
        int len = src.length();
        String blurStr = len < 4 ? "*" : "**";
        if (len <= 1) return blurStr;
        return src.substring(0, 1) + blurStr + (len > 2 ? src.substring(len - 1) : "");
    }

    @Nullable
    public static String blurMobile(@Nullable String mobile) {
        if (isBlank(mobile)) return mobile;
        if (mobile.length() < 4) return mobile.replaceAll("\\d", "*");
        return new StringBuilder(mobile).replace(3, 7, "****").toString();
    }

    @Nullable
    public static String blurPhone(@Nullable String phone) {
        if (isBlank(phone)) return phone;
        int len = phone.length();
        if (len <= 2) return phone.replaceAll("\\d", "*");
        if (len <= 6) return phone.substring(0, 2) + phone.substring(2).replaceAll("\\d", "*");
        int begin = len - 6;
        int end = len - 2;
        if (end > begin) {
            return phone.substring(0, begin) + phone.substring(begin, end).replaceAll("\\d", "*") + phone.substring(end);
        }
        return phone;
    }
}
