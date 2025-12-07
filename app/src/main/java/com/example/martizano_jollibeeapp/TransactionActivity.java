package com.example.martizano_jollibeeapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TransactionActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    EditText ogChicken, spicyChicken, bucketChicken, yumBurger, cheesyBurger, champBurger,
            spag, palabok, spagChicken, sundae, peachMango, cokeFloat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DatabaseHelper(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.transactionactivity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_transaction), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ogChicken = findViewById(R.id.quantity_origChicken);
        spicyChicken = findViewById(R.id.quantity_spicyChicken);
        bucketChicken = findViewById(R.id.quantity_bucketChicken);
        yumBurger = findViewById(R.id.quantity_yumBurger);
        cheesyBurger = findViewById(R.id.quantity_cheesyYum);
        champBurger = findViewById(R.id.quantity_champBurger);
        spag = findViewById(R.id.quantity_spag);
        palabok = findViewById(R.id.quantity_palabok);
        spagChicken = findViewById(R.id.quantity_spagChicken);
        sundae = findViewById(R.id.quantity_sundae);
        peachMango = findViewById(R.id.quantity_peachMango);
        cokeFloat = findViewById(R.id.quantity_cokeFloat);

        Button checkoutButton = findViewById(R.id.checkoutButton);
        checkoutButton.setOnClickListener(v -> goToCheckout());
    }

    private void goToCheckout() {

        String username = getIntent().getStringExtra("Username");
        if (username == null) username = "test";

        String customerName = getIntent().getStringExtra("customer_name");
        String datetime = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        int[] prices = {99, 109, 380, 50, 65, 120, 60, 85, 99, 45, 39, 59};
        int[] quantities = {
                parseQuantity(ogChicken.getText().toString()),
                parseQuantity(spicyChicken.getText().toString()),
                parseQuantity(bucketChicken.getText().toString()),
                parseQuantity(yumBurger.getText().toString()),
                parseQuantity(cheesyBurger.getText().toString()),
                parseQuantity(champBurger.getText().toString()),
                parseQuantity(spag.getText().toString()),
                parseQuantity(palabok.getText().toString()),
                parseQuantity(spagChicken.getText().toString()),
                parseQuantity(sundae.getText().toString()),
                parseQuantity(peachMango.getText().toString()),
                parseQuantity(cokeFloat.getText().toString())
        };

        String[] productNames = {
                "Original Chicken with Rice", "Spicy Chicken with Rice", "6 pcs Chicken Bucket",
                "Yum Burger", "Cheesy Yum Burger", "Champ Burger",
                "Jolly Spaghetti", "Palabok Fiesta", "Spaghetti with Chicken",
                "Sundae", "Peach Mango Pie", "Coke Float"
        };

        //calcu
        double subtotal = Computations.subtotalCalcu(prices, quantities);
        double vat = Computations.vatCalcu(subtotal);
        double total = Computations.totalCalcu(subtotal, vat);

        android.util.Log.d("TransactionActivity", "Attempting insertPurchase: username=" + username + ", customerName=" + customerName + ", datetime=" + datetime + ", total=" + total);

        // Fixed: Removed password parameter from insertPurchase call to match the updated DatabaseHelper method
        boolean inserted = dbHelper.insertPurchase(username, customerName, datetime, total);

        if (!inserted) {
            android.util.Log.e("TransactionActivity", "Failed to insert purchase into database!");
            Toast.makeText(this, "Failed to save purchase. Please try again.", Toast.LENGTH_LONG).show();
            return;
        } else {
            android.util.Log.d("TransactionActivity", "Purchase inserted successfully.");
        }

        StringBuilder orderSummary = new StringBuilder();
        for (int i = 0; i < productNames.length; i++) {
            if (quantities[i] > 0) {
                orderSummary.append(productNames[i])
                        .append(" x").append(quantities[i])
                        .append(" - ₱").append(prices[i] * quantities[i])
                        .append("\n");
            }
        }

        if (orderSummary.length() == 0) {
            Toast.makeText(this, "No items selected!", Toast.LENGTH_SHORT).show();
            return;
        }

        orderSummary.append("\nSubtotal: ₱").append(subtotal)
                .append("\nVAT (10%): ₱").append(vat)
                .append("\nTotal: ₱").append(total);

        Intent intent = new Intent(TransactionActivity.this, CheckOutActivity.class);
        intent.putExtra("orderSummary", orderSummary.toString());
        startActivity(intent);
    }

    private int parseQuantity(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}