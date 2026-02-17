package app.jaytarpara.wawidget;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextIntake, editTextBurn;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCalorieDeficitResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextIntake = findViewById(R.id.editTextIntake);
        editTextBurn = findViewById(R.id.editTextBurn);
        btnCalculate = findViewById(R.id.btnCalculateCalorieDeficit);
        btnCopy = findViewById(R.id.btnCopyCalorieDeficit);
        btnShare = findViewById(R.id.btnShareCalorieDeficit);
        btnReset = findViewById(R.id.btnResetCalorieDeficit);
        resultCard = findViewById(R.id.resultCardCalorieDeficit);
        textCalorieDeficitResult = findViewById(R.id.textCalorieDeficitResult);

        resultCard.setVisibility(View.VISIBLE);
        textCalorieDeficitResult.setText("Calorie deficit will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCalorieDeficit();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateCalorieDeficit() {
        String intakeStr = editTextIntake.getText().toString().trim();
        String burnStr = editTextBurn.getText().toString().trim();

        if (intakeStr.isEmpty() || burnStr.isEmpty()) {
            Toast.makeText(this, "Enter intake and burned calories.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double intake = Double.parseDouble(intakeStr);
            double burn = Double.parseDouble(burnStr);

            if (intake < 0 || burn < 0) {
                resultText = "Intake and burn must be ≥ 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double deficit = burn - intake;
                resultText = "Calorie Deficit: " + String.format("%.2f", deficit) + " kcal";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textCalorieDeficitResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textCalorieDeficitResult.setText("Calorie deficit will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CalorieDeficit Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextIntake.setText("");
        editTextBurn.setText("");
        resultText = "";
        textCalorieDeficitResult.setText("Calorie deficit will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}