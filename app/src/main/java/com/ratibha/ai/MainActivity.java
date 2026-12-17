package com.ratibha.ai;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout chat;
    private ScrollView chatScroll;
    private EditText input;
    private TextToSpeech tts;
    private SpeechRecognizer speech;
    private SharedPreferences memory;
    private static final String HISTORY = "chat_history";
    private static final int REQ_AUDIO = 41;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5, 12, 28));
        getWindow().setNavigationBarColor(Color.rgb(5, 12, 28));
        memory = getSharedPreferences("ratibha_memory", MODE_PRIVATE);
        buildUI();
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("mr", "IN"));
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED)
                    tts.setLanguage(new Locale("hi", "IN"));
            }
        });
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speech = SpeechRecognizer.createSpeechRecognizer(this);
            speech.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { addMessage("ऐकते आहे…", false); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onError(int e) { addMessage("आवाज समजला नाही. पुन्हा प्रयत्न करा.", false); }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty()) { input.setText(r.get(0)); sendMessage(); }
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
        }
    }

    private void buildUI() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(18, 24, 18, 16);
        page.setBackgroundColor(Color.rgb(5, 12, 28));
        setContentView(page);

        TextView title = new TextView(this);
        title.setText("RATIBHA AI");
        title.setTextColor(Color.rgb(89, 204, 255));
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, 54));

        TextView subtitle = new TextView(this);
        subtitle.setText("तुमची मराठी AI सहाय्यक  •  नमस्कार!");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        page.addView(subtitle, new LinearLayout.LayoutParams(-1, 36));

        chat = new LinearLayout(this);
        chat.setOrientation(LinearLayout.VERTICAL);
        chatScroll = new ScrollView(this);
        chatScroll.setFillViewport(true);
        chatScroll.setSmoothScrollingEnabled(true);
        chatScroll.addView(chat);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1);
        cp.topMargin = 12; cp.bottomMargin = 12;
        page.addView(chatScroll, cp);
        restoreHistory();
        if (chat.getChildCount() == 0) addMessage("नमस्कार! मी प्रतिभा. बोला ना, मी तुमची कशी मदत करू?", false);

        input = new EditText(this);
        input.setSingleLine(false);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint("इथे मराठीत लिहा…");
        input.setBackground(round(Color.rgb(19, 34, 58), 18));
        page.addView(input, new LinearLayout.LayoutParams(-1, 54));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        page.addView(buttons, new LinearLayout.LayoutParams(-1, 58));
        Button mic = makeButton("🎙 बोला");
        Button send = makeButton("पाठवा");
        Button clear = makeButton("इतिहास पुसा");
        buttons.addView(mic, new LinearLayout.LayoutParams(0, 48, 1));
        buttons.addView(send, new LinearLayout.LayoutParams(0, 48, 1));
        buttons.addView(clear, new LinearLayout.LayoutParams(0, 48, 1));
        mic.setOnClickListener(v -> startListening());
        send.setOnClickListener(v -> sendMessage());
        clear.setOnClickListener(v -> clearHistory());
    }

    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextColor(Color.WHITE);
        b.setBackground(round(Color.rgb(0, 112, 190), 16));
        return b;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private void addMessage(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText((user ? "तुम्ही: " : "प्रतिभा: ") + text);
        bubble.setTextColor(Color.WHITE); bubble.setTextSize(16);
        bubble.setPadding(14, 12, 14, 12);
        bubble.setBackground(round(user ? Color.rgb(15, 85, 130) : Color.rgb(24, 42, 67), 16));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 10;
        chat.addView(bubble, p);
        if (chatScroll != null) chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
        String old = memory.getString(HISTORY, "");
        String line = (user ? "तुम्ही: " : "प्रतिभा: ") + text;
        String combined = old.isEmpty() ? line : old + "\n" + line;
        String[] rows = combined.split("\n");
        if (rows.length > 200) {
            StringBuilder kept = new StringBuilder();
            for (int i = rows.length - 200; i < rows.length; i++) {
                if (kept.length() > 0) kept.append("\n");
                kept.append(rows[i]);
            }
            combined = kept.toString();
        }
        memory.edit().putString(HISTORY, combined).apply();
    }

    private void restoreHistory() {
        String saved = memory.getString(HISTORY, "");
        if (saved == null || saved.trim().isEmpty()) return;
        for (String line : saved.split("\\n")) {
            boolean user = line.startsWith("तुम्ही: ");
            String body = line.replaceFirst("^(तुम्ही: |प्रतिभा: )", "");
            TextView bubble = new TextView(this);
            bubble.setText(line); bubble.setTextColor(Color.WHITE); bubble.setTextSize(16);
            bubble.setPadding(14, 12, 14, 12);
            bubble.setBackground(round(user ? Color.rgb(15, 85, 130) : Color.rgb(24, 42, 67), 16));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = 10;
            chat.addView(bubble, p);
        }
        if (chatScroll != null) chatScroll.post(() -> chatScroll.fullScroll(View.FOCUS_DOWN));
    }
    private void clearHistory() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("इतिहास पुसायचा?")
            .setMessage("यामुळे या फोनवरील RATIBHA chat history हटवली जाईल.")
            .setNegativeButton("रद्द", null)
            .setPositiveButton("पुसा", (d, w) -> {
                memory.edit().remove(HISTORY).apply();
                chat.removeAllViews();
                addMessage("इतिहास पुसला आहे. नव्याने सुरुवात करूया!", false);
            }).show();
    }

    private void sendMessage() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        addMessage(text, true);
        input.setText("");
        String answer = localReply(text);
        addMessage(answer, false);
        if (tts != null) tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "ratibha_reply");
    }

    // Offline starter brain. A live generative AI requires a secure backend/API connection.
    private String localReply(String text) {
        String q = text.toLowerCase(Locale.ROOT).trim();
        if (q.startsWith("माझं नाव ") || q.startsWith("माझे नाव ")) {
            String name = text.substring(text.indexOf(' ') + 1).trim();
            if (name.startsWith("नाव ")) name = name.substring(4).trim();
            if (!name.isEmpty()) {
                memory.edit().putString("user_name", name).apply();
                return "छान! मी तुमचं नाव " + name + " म्हणून या फोनमध्ये सेव्ह केलं आहे. तुम्ही कधीही 'माझं नाव काय?' असं विचारू शकता.";
            }
        }
        if (q.contains("माझं नाव काय") || q.contains("मेरा नाम क्या")) {
            String name = memory.getString("user_name", "");
            return name.isEmpty() ? "तुम्ही अजून तुमचं नाव मला सांगितलेलं नाही." : "तुमचं नाव " + name + " आहे.";
        }
        if (q.contains("माझ्याबद्दल काय आठवत") || q.contains("काय आठवतं")) {
            String name = memory.getString("user_name", "");
            return name.isEmpty() ? "सध्या माझ्या फोनमधील मेमरीमध्ये काही वैयक्तिक माहिती सेव्ह नाही." : "मला आठवतं की तुमचं नाव " + name + " आहे.";
        }
        if (q.contains("माझं नाव विसर") || q.contains("नाव डिलीट")) {
            memory.edit().remove("user_name").apply();
            return "ठीक आहे. या फोनमधून सेव्ह केलेलं नाव हटवलं आहे.";
        }
        if (q.contains("नमस्कार") || q.contains("हाय") || q.contains("hello") || q.contains("good morning"))
            return "शुभ सकाळ! मी प्रतिभा. आज तुमचा दिवस छान जावो! काय मदत करू?";
        if (q.contains("तुझं नाव") || q.contains("तुमचं नाव") || q.contains("who are you"))
            return "माझं नाव प्रतिभा आहे. मी तुमची मराठी AI सहाय्यक आहे.";
        if (q.contains("वेळ") || q.contains("time"))
            return "फोनच्या स्टेटस बारमध्ये सध्याची वेळ पाहू शकता. मी अजून थेट घड्याळाशी जोडलेली नाही.";
        if (q.contains("आजची तारीख") || q.contains("आज तारीख") || q.contains("date"))
            return "आजची तारीख " + new java.text.SimpleDateFormat("dd MMMM yyyy", new Locale("mr", "IN")).format(new java.util.Date()) + " आहे.";
        if (q.contains("धन्यवाद") || q.contains("thanks"))
            return "तुमचं स्वागत आहे! अजून काही मदत हवी असेल तर सांगा.";
        if (q.contains("कशी आहेस") || q.contains("कसे आहात"))
            return "मी छान आहे! तुमच्याशी बोलून आनंद झाला. तुम्ही कसे आहात?";
        return "तुमचा मेसेज मला मिळाला. सध्या मी ऑफलाइन डेमो मोडमध्ये आहे; त्यामुळे सर्व प्रश्नांची उत्तरे देऊ शकत नाही. पूर्ण AI संभाषणासाठी सुरक्षित सर्व्हर आणि AI API जोडणे आवश्यक आहे.";
    }
    private void startListening() {
        if (speech == null) { addMessage("या फोनवर Speech Recognition उपलब्ध नाही. Google voice typing सुरू आहे का ते तपासा.", false); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO); return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "प्रतिभाशी बोला");
        try { speech.startListening(i); } catch (Exception ex) { addMessage("मायक्रोफोन सुरू करता आला नाही. परवानगी तपासा.", false); }
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_AUDIO && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED)
            startListening();
    }
    @Override protected void onDestroy() {
        if (speech != null) speech.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
