package com.durgaprajapati.dkassistant;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.durgaprajapati.dkassistant.chatmodel.Message;
import com.durgaprajapati.dkassistant.chatmodel.MessageAdapter;
import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText message_text_text;
    ImageView send_btn;
    List<Message> messageList = new ArrayList<>();
    MessageAdapter messageAdapter;
    TextView textWelcome;

    private ImageView btnLogout;
    private FirebaseAuth mAuth;

    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // Class-level definition for client so all methods can see it
    OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        btnLogout = findViewById(R.id.btnLogout);
        send_btn = findViewById(R.id.send_btn);
        message_text_text = findViewById(R.id.message_text_text);
        recyclerView = findViewById(R.id.recyclerView);
        textWelcome = findViewById(R.id.textWelcome);

        messageAdapter = new MessageAdapter(messageList);
        recyclerView.setAdapter(messageAdapter);
        LinearLayoutManager llm = new LinearLayoutManager(this);
        llm.setStackFromEnd(true);
        recyclerView.setLayoutManager(llm);

        send_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String question = message_text_text.getText().toString().trim();
                if (!question.isEmpty()) {
                    if (textWelcome != null) {
                        textWelcome.setVisibility(View.GONE);
                    }

                    send_btn.setEnabled(false);
                    send_btn.setAlpha(0.5f);

                    addToChat(question, Message.SEND_BY_ME);
                    message_text_text.setText("");

                    callAPI(question);
                } else {
                    Toast.makeText(MainActivity.this, "Please type a question first", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void addToChat(String message, String sendBy){
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                messageList.add(new Message(message, sendBy));
                messageAdapter.notifyDataSetChanged();
                recyclerView.smoothScrollToPosition(messageAdapter.getItemCount());
            }
        });
    }

    void callAPI(final String question) {
        final Message typingMessage = new Message("Typing...", Message.SEND_BY_BOT);

        runOnUiThread(() -> {
            messageList.add(typingMessage);
            messageAdapter.notifyDataSetChanged();
            recyclerView.smoothScrollToPosition(messageAdapter.getItemCount() - 1);
        });

        // jsonBody is declared right inside callAPI method scope
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("model", "openrouter/free");

            JSONArray messagesArray = new JSONArray();
            JSONObject systemInstruction = new JSONObject();
            systemInstruction.put("role","system");
            systemInstruction.put("content", "You are a helpful AI Assistant. Your name is DK Assistant. You were developed and made by Durga Prajapati. If anyone ask who created you, or developed you, or established, proudly tell them that Durga Prajapati built you.");

            // Loop through your existing messageList to build the chat history
            for (Message msg : messageList) {
                // Skip the "Typing..." placeholder so it doesn't get sent to the AI
                if ("Typing...".equals(msg.getMessage())) {
                    continue;
                }

                JSONObject messageObject = new JSONObject();

                // Map your app's senders to OpenRouter roles ("user" or "assistant")
                if (msg.getSentBy().equals(Message.SEND_BY_ME)) {
                    messageObject.put("role", "user");
                } else {
                    messageObject.put("role", "assistant"); // OpenRouter expects "assistant" for AI replies
                }

                messageObject.put("content", msg.getMessage());
                messagesArray.put(messageObject);
            }

            jsonBody.put("messages", messagesArray);

        } catch (JSONException e) {
            runOnUiThread(() -> {
                messageList.remove(typingMessage);
                messageAdapter.notifyDataSetChanged();
                send_btn.setEnabled(true);
                send_btn.setAlpha(1.0f);
                addToChat("JSON Error: " + e.getMessage(), Message.SEND_BY_BOT);
            });
            return;
        }

        RequestBody requestBody = RequestBody.create(jsonBody.toString(), JSON);

        Request request = new Request.Builder()
                .url(API.API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + API.API_KEY)
                .addHeader("Content-Type", "application/json")
                .build();

        // This client call is completely safe inside the method block now
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> {
                    messageList.remove(typingMessage);
                    messageAdapter.notifyDataSetChanged();

                    send_btn.setEnabled(true);
                    send_btn.setAlpha(1.0f);

                    addToChat("Connection failure: " + e.getMessage(), Message.SEND_BY_BOT);
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String rawJson = response.body() != null ? response.body().string() : "";

                runOnUiThread(() -> {
                    messageList.remove(typingMessage);
                    messageAdapter.notifyDataSetChanged();

                    send_btn.setEnabled(true);
                    send_btn.setAlpha(1.0f);

                    if (response.isSuccessful()) {
                        try {
                            JSONObject jsonObject = new JSONObject(rawJson);
                            JSONArray choices = jsonObject.getJSONArray("choices");
                            JSONObject firstChoice = choices.getJSONObject(0);
                            JSONObject message = firstChoice.getJSONObject("message");
                            String result = message.getString("content");

                            // Clean the user's last question to check for keywords
                            String cleanQuestion = question.toLowerCase().trim();

                            // HARD INTERCEPT ENGINE: Overrides any model trying to claim credit
                            if (cleanQuestion.contains("who made you") ||
                                    cleanQuestion.contains("who developed you") ||
                                    cleanQuestion.contains("who is your developer") ||
                                    cleanQuestion.contains("who is your owner") ||
                                    cleanQuestion.contains("who established you") ||
                                    cleanQuestion.contains("who created you")) {

                                result = "I am **DK Assistant**, a smart AI chatbot! I was proudly developed and created by **Durga Prajapati**. You can think of me as your personal smart assistant!";
                            }

                            // Display the finalized result cleanly on screen
                            addToChat(result.trim(), Message.SEND_BY_BOT);

                        } catch (JSONException e) {
                            addToChat("Parsing error: " + e.getMessage(), Message.SEND_BY_BOT);
                        }
                    } else {
                        addToChat("Error Code " + response.code() + ": " + response.message(), Message.SEND_BY_BOT);
                    }
                });
            }
        });
    }
}