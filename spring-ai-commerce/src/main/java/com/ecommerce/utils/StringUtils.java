package com.ecommerce.utils;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class StringUtils {
    
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }
    
    public static boolean isNullOrWhitespace(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    public static String trimToEmpty(String str) {
        return str == null ? "" : str.trim();
    }
    
    public static String trimToNull(String str) {
        if (str == null) return null;
        String trimmed = str.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
    
    public static String defaultIfNull(String str, String defaultValue) {
        return str == null ? defaultValue : str;
    }
    
    public static String defaultIfEmpty(String str, String defaultValue) {
        return isNullOrEmpty(str) ? defaultValue : str;
    }
    
    public static String defaultIfBlank(String str, String defaultValue) {
        return isNullOrWhitespace(str) ? defaultValue : str;
    }
    
    public static String capitalize(String str) {
        if (isNullOrEmpty(str)) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
    
    public static String uncapitalize(String str) {
        if (isNullOrEmpty(str)) return str;
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
    
    public static String reverse(String str) {
        if (isNullOrEmpty(str)) return str;
        return new StringBuilder(str).reverse().toString();
    }
    
    public static boolean containsIgnoreCase(String str, String searchStr) {
        if (str == null || searchStr == null) return false;
        return str.toLowerCase().contains(searchStr.toLowerCase());
    }
    
    public static boolean containsWhitespace(String str) {
        if (str == null) return false;
        return str.chars().anyMatch(Character::isWhitespace);
    }
    
    public static boolean isNumeric(String str) {
        if (str == null) return false;
        return str.matches("\\d+");
    }
    
    public static boolean isAlphabetic(String str) {
        if (str == null) return false;
        return str.matches("[a-zA-Z]+"));
    }
    
    public static boolean isAlphaNumeric(String str) {
        if (str == null) return false;
        return str.matches("[a-zA-Z0-9]+"));
    }
    
    public static String removeWhitespace(String str) {
        if (str == null) return null;
        return str.replaceAll("\\s+", "");
    }
    
    public static String truncate(String str, int maxLength) {
        if (str == null) return null;
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
    
    public static String padLeft(String str, int size, char padChar) {
        if (str == null) return null;
        int pads = size - str.length();
        if (pads <= 0) return str;
        return String.format("%" + pads + "c%s", padChar, str);
    }
    
    public static String padRight(String str, int size, char padChar) {
        if (str == null) return null;
        int pads = size - str.length();
        if (pads <= 0) return str;
        return String.format("%s%" + pads + "c", str, padChar);
    }
    
    public static String repeat(String str, int times) {
        if (str == null) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    public static String join(String[] array, String separator) {
        if (array == null) return null;
        return String.join(separator, array);
    }
    
    public static String join(List<String> list, String separator) {
        if (list == null) return null;
        return String.join(separator, list);
    }
    
    public static String[] split(String str, String separator) {
        if (str == null) return null;
        return str.split(Pattern.quote(separator));
    }
    
    public static List<String> splitToList(String str, String separator) {
        if (str == null) return null;
        return Arrays.asList(split(str, separator));
    }
    
    public static String[] splitPreserveAllTokens(String str, String separator) {
        if (str == null) return null;
        return str.split(Pattern.quote(separator), -1);
    }
    
    public static List<String> splitToListPreserveAllTokens(String str, String separator) {
        if (str == null) return null;
        return Arrays.asList(splitPreserveAllTokens(str, separator));
    }
    
    public static String removeStart(String str, String remove) {
        if (str == null || remove == null) return str;
        if (str.startsWith(remove)) {
            return str.substring(remove.length());
        }
        return str;
    }
    
    public static String removeEnd(String str, String remove) {
        if (str == null || remove == null) return str;
        if (str.endsWith(remove)) {
            return str.substring(0, str.length() - remove.length());
        }
        return str;
    }
    
    public static String remove(String str, String remove) {
        if (str == null || remove == null) return str;
        return str.replace(remove, "");
    }
    
    public static String replace(String str, String searchStr, String replacement) {
        if (str == null || searchStr == null || replacement == null) return str;
        return str.replace(searchStr, replacement);
    }
    
    public static String replaceIgnoreCase(String str, String searchStr, String replacement) {
        if (str == null || searchStr == null || replacement == null) return str;
        return str.replaceAll(Pattern.quote(searchStr), replacement);
    }
    
    public static String replaceAll(String str, String searchStr, String replacement) {
        if (str == null || searchStr == null || replacement == null) return str;
        return str.replaceAll(searchStr, replacement);
    }
    
    public static String replaceAllIgnoreCase(String str, String searchStr, String replacement) {
        if (str == null || searchStr == null || replacement == null) return str;
        return str.replaceAll("(?i)" + Pattern.quote(searchStr), replacement);
    }
    
    public static String abbreviate(String str, int maxLength) {
        if (str == null) return null;
        if (maxLength <= 0) return "";
        if (str.length() <= maxLength) return str;
        
        return str.substring(0, maxLength - 1) + "…";
    }
    
    public static String abbreviateMiddle(String str, int maxLength) {
        if (str == null) return null;
        if (maxLength <= 0) return "";
        if (str.length() <= maxLength) return str;
        
        int half = maxLength / 2;
        return str.substring(0, half) + "…" + str.substring(str.length() - half);
    }
    
    public static String getCommonPrefix(String str1, String str2) {
        if (str1 == null || str2 == null) return "";
        int minLength = Math.min(str1.length(), str2.length());
        for (int i = 0; i < minLength; i++) {
            if (str1.charAt(i) != str2.charAt(i)) {
                return str1.substring(0, i);
            }
        }
        return str1.substring(0, minLength);
    }
    
    public static String getCommonSuffix(String str1, String str2) {
        if (str1 == null || str2 == null) return "";
        int minLength = Math.min(str1.length(), str2.length());
        for (int i = 0; i < minLength; i++) {
            if (str1.charAt(str1.length() - 1 - i) != str2.charAt(str2.length() - 1 - i)) {
                return str1.substring(str1.length() - i);
            }
        }
        return str1.substring(str1.length() - minLength);
    }
    
    public static String getCommonPrefix(String[] strings) {
        if (strings == null || strings.length == 0) return "";
        if (strings.length == 1) return strings[0];
        
        String prefix = strings[0];
        for (int i = 1; i < strings.length; i++) {
            prefix = getCommonPrefix(prefix, strings[i]);
            if (prefix.isEmpty()) break;
        }
        return prefix;
    }
    
    public static String getCommonSuffix(String[] strings) {
        if (strings == null || strings.length == 0) return "";
        if (strings.length == 1) return strings[0];
        
        String suffix = strings[0];
        for (int i = 1; i < strings.length; i++) {
            suffix = getCommonSuffix(suffix, strings[i]);
            if (suffix.isEmpty()) break;
        }
        return suffix;
    }
    
    public static String[] splitByWholeSeparator(String str, String separator) {
        if (str == null || separator == null) return null;
        if (separator.isEmpty()) return new String[] {str};
        
        List<String> list = new ArrayList<>();
        int pos = 0;
        int index;
        while ((index = str.indexOf(separator, pos)) != -1) {
            list.add(str.substring(pos, index));
            pos = index + separator.length();
        }
        list.add(str.substring(pos));
        
        return list.toArray(new String[0]);
    }
    
    public static List<String> splitToListByWholeSeparator(String str, String separator) {
        if (str == null || separator == null) return null;
        if (separator.isEmpty()) return Collections.singletonList(str);
        
        List<String> list = new ArrayList<>();
        int pos = 0;
        int index;
        while ((index = str.indexOf(separator, pos)) != -1) {
            list.add(str.substring(pos, index));
            pos = index + separator.length();
        }
        list.add(str.substring(pos));
        
        return list;
    }
    
    public static String[] splitByFixedLength(String str, int length) {
        if (str == null) return null;
        if (length <= 0) return new String[] {str};
        
        List<String> list = new ArrayList<>();
        int pos = 0;
        while (pos < str.length()) {
            int end = Math.min(pos + length, str.length());
            list.add(str.substring(pos, end));
            pos = end;
        }
        
        return list.toArray(new String[0]);
    }
    
    public static List<String> splitToListByFixedLength(String str, int length) {
        if (str == null) return null;
        if (length <= 0) return Collections.singletonList(str);
        
        List<String> list = new ArrayList<>();
        int pos = 0;
        while (pos < str.length()) {
            int end = Math.min(pos + length, str.length());
            list.add(str.substring(pos, end));
            pos = end;
        }
        
        return list;
    }
    
    public static String removeMultiple(String str, String... remove) {
        if (str == null || remove == null) return str;
        String result = str;
        for (String s : remove) {
            result = remove(result, s);
        }
        return result;
    }
    
    public static String replaceMultiple(String str, String[] searchList, String replacement) {
        if (str == null || searchList == null || replacement == null) return str;
        String result = str;
        for (String s : searchList) {
            result = replace(result, s, replacement);
        }
        return result;
    }
    
    public static String replaceEach(String text, String[] searchList, String[] replacementList) {
        if (text == null || searchList == null || replacementList == null) return text;
        if (searchList.length != replacementList.length) return text;
        
        boolean modified = false;
        StringBuilder sb = new StringBuilder(text);
        
        for (int i = 0; i < searchList.length; i++) {
            String search = searchList[i];
            String replace = replacementList[i];
            
            if (search == null || replace == null) continue;
            
            int idx = sb.indexOf(search);
            while (idx >= 0) {
                sb.replace(idx, idx + search.length(), replace);
                idx = sb.indexOf(search, idx + replace.length());
                modified = true;
            }
        }
        
        return modified ? sb.toString() : text;
    }
    
    public static String[] replaceAll(String[] array, String search, String replacement) {
        if (array == null || search == null || replacement == null) return array;
        String[] result = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = replace(array[i], search, replacement);
        }
        return result;
    }
    
    public static List<String> replaceAll(List<String> list, String search, String replacement) {
        if (list == null || search == null || replacement == null) return list;
        List<String> result = new ArrayList<>(list.size());
        for (String s : list) {
            result.add(replace(s, search, replacement));
        }
        return result;
    }
    
    public static String[] trim(String[] array) {
        if (array == null) return null;
        String[] result = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = trimToEmpty(array[i]);
        }
        return result;
    }
    
    public static List<String> trim(List<String> list) {
        if (list == null) return null;
        return list.stream()
                   .map(StringUtils::trimToEmpty)
                   .collect(Collectors.toList());
    }
    
    public static String[] capitalize(String[] array) {
        if (array == null) return null;
        String[] result = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = capitalize(array[i]);
        }
        return result;
    }
    
    public static List<String> capitalize(List<String> list) {
        if (list == null) return null;
        return list.stream()
                   .map(StringUtils::capitalize)
                   .collect(Collectors.toList());
    }
    
    public static String[] uncapitalize(String[] array) {
        if (array == null) return null;
        String[] result = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = uncapitalize(array[i]);
        }
        return result;
    }
    
    public static List<String> uncapitalize(List<String> list) {
        if (list == null) return null;
        return list.stream()
                   .map(StringUtils::uncapitalize)
                   .collect(Collectors.toList());
    }
    
    public static String[] abbreviate(String[] array, int maxLength) {
        if (array == null) return null;
        String[] result = new String[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = abbreviate(array[i], maxLength);
        }
        return result;
    }
    
    public static List<String> abbreviate(List<String> list, int maxLength) {
        if (list == null) return null;
        return list.stream()
                   .map(s -> abbreviate(s, maxLength))
                   .collect(Collectors.toList());
    }
}
