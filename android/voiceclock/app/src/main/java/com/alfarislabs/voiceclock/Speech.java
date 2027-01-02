package com.alfarislabs.voiceclock;

import java.util.Locale;
import java.util.regex.Pattern;

/** Plain text rules for reading notifications (no Android classes, so it can be tested on a PC). */
final class Speech {
    private static final Pattern NUMBER = Pattern.compile("\\p{Nd}(?:[ -]?\\p{Nd}){3,7}");
    private static final Pattern WORD = Pattern.compile(
            "(?<![\\p{L}])(otp|code|pin|password|passcode|verification|vérification|mot de passe|token|recharge|balance|solde)(?![\\p{L}])|কোড|ওটিপি|পিন|পাসওয়ার্ড|টোকেন|রিচার্জ|ব্যালেন্স",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern LINK = Pattern.compile("https?://\\S+|www\\.\\S+");
    private static final Pattern FRENCH = Pattern.compile(
            "(?<![\\p{L}])(bonjour|bonsoir|salut|merci|je|tu|vous|nous|c'est|est|pas|oui|non|avec|pour|dans|une|des|les|pain|demain|aujourd'hui)(?![\\p{L}])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** Is minute-of-day m inside [from, to)? The range may cross midnight. */
    static boolean between(int m, int from, int to) {
        return from <= to ? m >= from && m < to : m >= from || m < to;
    }

    /** True when the text contains one of the comma separated names or words. */
    static boolean important(String text, String list) {
        String t = text.toLowerCase(Locale.ROOT);
        for (String w : list.split("[,،\n]")) {
            w = w.trim().toLowerCase(Locale.ROOT);
            if (w.length() >= 2 && t.contains(w)) return true;
        }
        return false;
    }

    static String nothing(String v) {
        if ("fr".equals(v)) return "Aucune notification non lue.";
        if ("en".equals(v)) return "No unread notifications.";
        return "না দেখা কোনো নোটিফিকেশন নেই।";
    }

    static String urgent(String v) { return "fr".equals(v) ? "Important. " : "en".equals(v) ? "Important. " : "জরুরি। "; }

    static String count(String v, int n) {
        if ("fr".equals(v)) return "Vous avez " + n + " notifications non lues.";
        if ("en".equals(v)) return "You have " + n + " unread notifications.";
        return "তোমার " + bn(n) + "টা না দেখা নোটিফিকেশন আছে।";
    }

    static String battery(String v, int pct, boolean full) {
        if ("fr".equals(v)) return full ? "Batterie pleine, vous pouvez débrancher." : "Batterie faible, " + pct + " pour cent.";
        if ("en".equals(v)) return full ? "Battery full, you can unplug." : "Battery low, " + pct + " percent.";
        return full ? "চার্জ পুরো হয়ে গেছে, চার্জার খুলতে পারো।" : "ব্যাটারি কমে গেছে, আছে " + bn(pct) + " শতাংশ।";
    }

    static String bn(int n) {
        StringBuilder b = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray()) b.append((char) ('০' + (c - '0')));
        return b.toString();
    }

    static boolean secret(String s) { return WORD.matcher(s).find() && NUMBER.matcher(s).find(); }

    private static final Pattern LONG_NUMBER = Pattern.compile("\\+?\\p{Nd}(?:[ .-]?\\p{Nd}){5,}");

    /** Phone numbers, tokens and references are not worth hearing. */
    static String noNumbers(String s) { return LONG_NUMBER.matcher(s).replaceAll(" ").trim(); }

    static String clean(String s) {
        s = noNumbers(LINK.matcher(s).replaceAll(" link "));
        return s.length() > 300 ? s.substring(0, 300) : s;
    }

    /** Which voice suits the message: Bengali letters, French words or accents, otherwise English. */
    static String language(String s, String fallback) {
        int bn = 0, latin = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x0980 && c <= 0x09FF) bn++;
            else if (Character.isLetter(c)) latin++;
        }
        if (bn + latin == 0) return fallback;
        if (bn * 2 >= latin) return "bn";
        if (FRENCH.matcher(s).find() || s.toLowerCase(Locale.ROOT).matches("(?s).*[éèêàçùîôœ].*")) return "fr";
        return "en";
    }

    private static final Pattern UNREAD = Pattern.compile("\\(\\s*\\p{Nd}+\\s+(?:new\\s+|nouveaux\\s+)?(?:messages?|মেসেজ|টি)[^)]*\\)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** Chat titles such as "Family (4 messages): Karim" without the counter and long numbers. */
    static String sender(String title) { return noNumbers(UNREAD.matcher(title).replaceAll("")).replaceAll("\\s+:", ":").trim(); }

    static String messageHead(String v, String app, String from) {
        if ("fr".equals(v)) return from.isEmpty() ? "Un message sur " + app + "." : from + " a envoyé un message sur " + app + ".";
        if ("en".equals(v)) return from.isEmpty() ? "A message on " + app + "." : from + " sent a message on " + app + ".";
        return from.isEmpty() ? app + " থেকে একটা মেসেজ এসেছে।" : app + " থেকে " + from + " মেসেজ পাঠিয়েছে।";
    }

    static boolean missedCall(String s) {
        String t = s.toLowerCase(Locale.ROOT);
        return (t.contains("missed") && t.contains("call")) || (t.contains("appel") && t.contains("manqué")) || t.contains("মিসড কল") || t.contains("মিস কল");
    }

    static String callHead(String v, String app, String from) {
        if ("fr".equals(v)) return "Appel manqué sur " + app + (from.isEmpty() ? "." : ", de " + from + ".");
        if ("en".equals(v)) return "Missed call on " + app + (from.isEmpty() ? "." : " from " + from + ".");
        return app + " এ মিসড কল" + (from.isEmpty() ? "।" : ", " + from + "।");
    }

    static String mailHead(String v, String app, String from) {
        if ("fr".equals(v)) return "E-mail sur " + app + (from.isEmpty() ? "." : ", de " + from + ".");
        if ("en".equals(v)) return "Email on " + app + (from.isEmpty() ? "." : " from " + from + ".");
        return app + " এ ইমেইল এসেছে" + (from.isEmpty() ? "।" : ", " + from + "।");
    }

    static String head(String v, String app, String from) {
        if ("fr".equals(v)) return app + (from.isEmpty() ? "." : ", de " + from + ".");
        if ("en".equals(v)) return app + (from.isEmpty() ? "." : ", from " + from + ".");
        return app + (from.isEmpty() ? " থেকে নোটিফিকেশন।" : " থেকে, " + from + "।");
    }

    static String secretNote(String v) {
        if ("fr".equals(v)) return "Il contient un code secret.";
        if ("en".equals(v)) return "It contains a secret code.";
        return "এতে একটা গোপন কোড আছে।";
    }
}
