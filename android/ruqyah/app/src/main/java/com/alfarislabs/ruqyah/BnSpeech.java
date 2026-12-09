package com.alfarislabs.ruqyah;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import java.util.Locale;

/** Reads the Bengali (or English) meaning of an ayah aloud with the phone's own text-to-speech voice. */
public class BnSpeech {
    private final WebView web;
    private TextToSpeech tts;
    private boolean ready = false;
    private int lastChunk = 0;
    private String langNow = "";

    BnSpeech(Context ctx, WebView web) {
        this.web = web;
        try {
            tts = new TextToSpeech(ctx.getApplicationContext(), status -> ready = (status == TextToSpeech.SUCCESS));
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { }
                @Override public void onDone(String id) { finish(id, "done"); }
                @Override public void onError(String id) { finish(id, "error"); }
            });
        } catch (Exception e) {
            tts = null;
        }
    }

    private void finish(String id, String how) {
        if (id != null && id.equals("m" + lastChunk)) {
            web.post(() -> web.evaluateJavascript("window.__ttsDone&&window.__ttsDone('" + how + "')", null));
        }
    }

    private boolean pickLocale(String lang) {
        Locale[] tries = "bn".equals(lang)
                ? new Locale[]{new Locale("bn", "BD"), new Locale("bn", "IN"), new Locale("bn")}
                : new Locale[]{Locale.US, Locale.ENGLISH};
        for (Locale l : tries) {
            int r = tts.isLanguageAvailable(l);
            if (r >= TextToSpeech.LANG_AVAILABLE) {
                tts.setLanguage(l);
                return true;
            }
        }
        return false;
    }

    /** "ok", "nolang" (no voice for the language) or "notts" (engine not ready). */
    @JavascriptInterface
    public String speak(String text, String lang, float rate) {
        if (tts == null || !ready) return "notts";
        if (!lang.equals(langNow)) {
            if (!pickLocale(lang)) return "nolang";
            langNow = lang;
        }
        tts.setSpeechRate(rate);
        tts.stop();
        String[] parts = text.split("(?<=[।.?!])\\s+");
        int n = 0;
        for (String p : parts) if (!p.trim().isEmpty()) n++;
        lastChunk = n - 1;
        int i = 0;
        for (String p : parts) {
            if (p.trim().isEmpty()) continue;
            tts.speak(p.trim(), i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "m" + i);
            i++;
        }
        return n == 0 ? "notts" : "ok";
    }

    @JavascriptInterface
    public void stop() {
        if (tts != null) {
            lastChunk = -1;
            tts.stop();
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
