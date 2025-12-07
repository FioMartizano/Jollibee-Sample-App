package com.example.martizano_jollibeeapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CheckOutActivity extends AppCompatActivity {

    TextView orderSummaryText;
    Button payNowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.checkoutactivity);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_checkout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        orderSummaryText = findViewById(R.id.orderSummaryText);
        payNowButton = findViewById(R.id.payNowButton);

        String orderSummary = getIntent().getStringExtra("orderSummary");
        if (orderSummary != null && !orderSummary.isEmpty()) {
            orderSummaryText.setText(orderSummary);
        } else {
            orderSummaryText.setText("No items selected!");
        }

        payNowButton.setOnClickListener(v ->
                Toast.makeText(this, "Payment Successful! Thank you for ordering from Jollibee!", Toast.LENGTH_LONG).show()
        );
    }
}
