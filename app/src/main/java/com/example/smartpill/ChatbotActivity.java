package com.example.smartpill;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONObject;

public class ChatbotActivity extends AppCompatActivity {

    LinearLayout chatLayout;
    EditText input;
    ScrollView scroll;
    Button send;

    String URL = "http://192.168.16.15:3000/chatbot"; // change

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        chatLayout = findViewById(R.id.chatLayout);
        input = findViewById(R.id.input);
        scroll = findViewById(R.id.scroll);
        send = findViewById(R.id.send);

        send.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage(){
        String msg = input.getText().toString().trim();
        if(msg.isEmpty()) return;

        addMessage("You: "+msg,true);
        input.setText("");

        try{
            JSONObject obj = new JSONObject();
            obj.put("question",msg);

            JsonObjectRequest req = new JsonObjectRequest(
                    Request.Method.POST,
                    URL,
                    obj,
                    res->{
                        String reply = res.optString("reply","No answer found");
                        addMessage("Bot: "+reply,false);
                    },
                    err-> addMessage("Error: "+err.getMessage(),false)
            );

            Volley.newRequestQueue(this).add(req);

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void addMessage(String text, boolean user){
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setPadding(15,10,15,10);
        tv.setBackgroundColor(user?0xFFD0F0C0:0xFFE0E0E0);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(10,10,10,10);
        tv.setLayoutParams(params);

        chatLayout.addView(tv);

        scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
}
