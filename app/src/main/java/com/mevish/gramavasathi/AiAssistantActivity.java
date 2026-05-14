package com.mevish.gramavasathi;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * AiAssistantActivity — GenAI Integration Screen
 * Uses Google Gemini API (gemini-1.5-flash) to answer guest questions
 * about rural homestays, activities, and travel tips.
 *
 * ─────────────────────────────────────────────────────
 * HOW TO SET UP YOUR GEMINI API KEY:
 *   1. Go to https://aistudio.google.com/app/apikey
 *   2. Create a free API key
 *   3. Replace YOUR_GEMINI_API_KEY_HERE below with your key
 * ─────────────────────────────────────────────────────
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class AiAssistantActivity extends AppCompatActivity {

    // ── REPLACE THIS WITH YOUR ACTUAL GEMINI API KEY ──────────────────
    private static final String GEMINI_API_KEY = "AIzaSyCuoR8K195i0lZNDlfclhtVDk8ecpSMScM";
    // ──────────────────────────────────────────────────────────────────

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key="
            + GEMINI_API_KEY;

    // System context sent with every request to keep answers relevant
    private static final String SYSTEM_CONTEXT =
            "You are a helpful travel assistant for Grama-Vasathi, a rural homestay app in India. "
            + "Help guests find suitable homestays, understand village activities like cow milking, "
            + "field plowing, local cooking, birdwatching and nature treks. "
            + "Give friendly, concise answers in 2-4 sentences. "
            + "If asked about pricing, note it varies from ₹700 to ₹1500 per night. "
            + "Recommend Karnataka and Kerala villages prominently.";

    RecyclerView recyclerChat;
    EditText etUserMessage;
    Button btnSendMessage, btnPrompt1, btnPrompt2, btnPrompt3, btnPrompt4;

    List<ChatMessage> chatMessages = new ArrayList<>();
    ChatAdapter chatAdapter;
    LinearLayoutManager layoutManager;

    Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        // ── Bind views ────────────────────────────────────────────────
        recyclerChat    = findViewById(R.id.recyclerChat);
        etUserMessage   = findViewById(R.id.etUserMessage);
        btnSendMessage  = findViewById(R.id.btnSendMessage);
        btnPrompt1      = findViewById(R.id.btnPrompt1);
        btnPrompt2      = findViewById(R.id.btnPrompt2);
        btnPrompt3      = findViewById(R.id.btnPrompt3);
        btnPrompt4      = findViewById(R.id.btnPrompt4);

        // ── RecyclerView setup ────────────────────────────────────────
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);     // newest messages at bottom
        recyclerChat.setLayoutManager(layoutManager);
        chatAdapter = new ChatAdapter(this, chatMessages);
        recyclerChat.setAdapter(chatAdapter);

        // ── Welcome message from AI ───────────────────────────────────
        addAiMessage("🌾 Namaste! I am your Grama-Vasathi AI assistant. "
                + "Ask me anything about rural homestays, village activities, or travel tips!");

        // ── Send button ───────────────────────────────────────────────
        btnSendMessage.setOnClickListener(v -> {
            String text = etUserMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                sendUserMessage(text);
                etUserMessage.setText("");
            }
        });

        // ── Quick prompt chips ────────────────────────────────────────
        btnPrompt1.setOnClickListener(v -> sendUserMessage("Which are the best villages for rural homestays in Karnataka?"));
        btnPrompt2.setOnClickListener(v -> sendUserMessage("What activities can I do at a rural homestay?"));
        btnPrompt3.setOnClickListener(v -> sendUserMessage("Give me budget travel tips for rural homestays in India."));
        btnPrompt4.setOnClickListener(v -> sendUserMessage("What should I pack for a rural homestay trip?"));
    }

    /** Adds a user message bubble, shows a loading AI message, then calls Gemini API */
    private void sendUserMessage(String userText) {
        // Add user bubble
        chatMessages.add(new ChatMessage(userText, ChatMessage.TYPE_USER));
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();

        // Add a "typing..." placeholder
        chatMessages.add(new ChatMessage("🤔 Thinking...", ChatMessage.TYPE_AI));
        int loadingIndex = chatMessages.size() - 1;
        chatAdapter.notifyItemInserted(loadingIndex);
        scrollToBottom();

        // Disable send while waiting
        btnSendMessage.setEnabled(false);

        // Call Gemini on a background thread (no network on main thread)
        new Thread(() -> {
            String aiReply = callGeminiApi(userText);

            mainHandler.post(() -> {
                // Replace the "Thinking..." placeholder with the real answer
                chatMessages.set(loadingIndex, new ChatMessage(aiReply, ChatMessage.TYPE_AI));
                chatAdapter.notifyItemChanged(loadingIndex);
                scrollToBottom();
                btnSendMessage.setEnabled(true);
            });
        }).start();
    }

    /** Calls the Gemini REST API and returns the text response */
    private String callGeminiApi(String userInput) {
        try {
            URL url = new URL(GEMINI_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);

            // Build the request JSON body
            // We inject the system context as the first user turn for simplicity
            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();

            // Context message
            JSONObject contextContent = new JSONObject();
            contextContent.put("role", "user");
            JSONArray contextParts = new JSONArray();
            JSONObject contextPart = new JSONObject();
            contextPart.put("text", SYSTEM_CONTEXT);
            contextParts.put(contextPart);
            contextContent.put("parts", contextParts);
            contents.put(contextContent);

            // Context acknowledgement (required for multi-turn)
            JSONObject ackContent = new JSONObject();
            ackContent.put("role", "model");
            JSONArray ackParts = new JSONArray();
            JSONObject ackPart = new JSONObject();
            ackPart.put("text", "Understood! I am ready to help guests of Grama-Vasathi.");
            ackParts.put(ackPart);
            ackContent.put("parts", ackParts);
            contents.put(ackContent);

            // Actual user question
            JSONObject userContent = new JSONObject();
            userContent.put("role", "user");
            JSONArray userParts = new JSONArray();
            JSONObject userPart = new JSONObject();
            userPart.put("text", userInput);
            userParts.put(userPart);
            userContent.put("parts", userParts);
            contents.put(userContent);

            requestBody.put("contents", contents);

            // Write body
            try (OutputStream os = conn.getOutputStream()) {
                os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            InputStream is = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();

            // Read response
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }

            if (responseCode != 200) {
                return "⚠️ Error " + responseCode + ": " + sb.toString();
            }

            // Parse the response JSON
            JSONObject responseJson = new JSONObject(sb.toString());
            return responseJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text");

        } catch (Exception e) {
            return "⚠️ Could not connect to AI. Please check your internet connection.\n"
                    + "(Error: " + e.getMessage() + ")";
        }
    }

    private void addAiMessage(String text) {
        chatMessages.add(new ChatMessage(text, ChatMessage.TYPE_AI));
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
    }

    private void scrollToBottom() {
        recyclerChat.postDelayed(() ->
                recyclerChat.smoothScrollToPosition(chatMessages.size() - 1), 100);
    }
}
