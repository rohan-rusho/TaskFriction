package com.monilultramaxp.taskfriction;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTaskCount, editTextInterruptions;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTaskFrictionResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTaskCount = findViewById(R.id.editTextTaskCount);
        editTextInterruptions = findViewById(R.id.editTextInterruptions);
        btnCalculate = findViewById(R.id.btnCalculateTaskFriction);
        btnCopy = findViewById(R.id.btnCopyTaskFriction);
        btnShare = findViewById(R.id.btnShareTaskFriction);
        btnReset = findViewById(R.id.btnResetTaskFriction);
        resultCard = findViewById(R.id.resultCardTaskFriction);
        textTaskFrictionResult = findViewById(R.id.textTaskFrictionResult);

        resultCard.setVisibility(View.VISIBLE);
        textTaskFrictionResult.setText("Friction score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateFrictionScore());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFrictionScore() {
        String taskStr = editTextTaskCount.getText().toString().trim();
        String intStr = editTextInterruptions.getText().toString().trim();

        if (taskStr.isEmpty() || intStr.isEmpty()) {
            Toast.makeText(this, "Enter both task count and interruptions.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int task = Integer.parseInt(taskStr);
            int interruptions = Integer.parseInt(intStr);

            if (task < 0 || interruptions < 0) {
                resultText = "Task and interruptions ≥ 0.";
            } else {
                int score = task + (interruptions * 3);
                String level;
                if (score < 7) level = "Low friction";
                else if (score < 14) level = "Moderate friction";
                else if (score < 20) level = "High friction";
                else level = "Extreme friction";
                resultText = "Friction Score: " + score + "\n" + level;
            }

            textTaskFrictionResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Friction Score:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Friction Score:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textTaskFrictionResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Friction Score:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TaskFriction Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Friction Score:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTaskCount.setText("");
        editTextInterruptions.setText("");
        resultText = "";
        textTaskFrictionResult.setText("Friction score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}