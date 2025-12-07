package com.example.martizano_jollibeeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText UserLogin, PassLogin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loginactivity);

        db = new DatabaseHelper(this);
        UserLogin = findViewById(R.id.edit_loginUserName);
        PassLogin = findViewById(R.id.edit_loginPass);
    }

    public void onClickLogin(View view) {
        String username = UserLogin.getText().toString().trim();
        String password = PassLogin.getText().toString().trim();


        if (db.checkUser(username, password)) {

            String fullName = db.getFullName(username);

            Toast.makeText(this, "Welcome, " + fullName + "!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, TransactionActivity.class);
            intent.putExtra("customer_name", fullName);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Incorrect Username or Password.", Toast.LENGTH_SHORT).show();
        }
    }
}
