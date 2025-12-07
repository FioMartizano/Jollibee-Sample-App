package com.example.martizano_jollibeeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegistrationActivity extends AppCompatActivity {
    EditText Fname, Lname, Username, Password;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registrationactivity);

        db = new DatabaseHelper(this);

        Fname = findViewById(R.id.edit_fName);
        Lname = findViewById(R.id.edit_lName);
        Username = findViewById(R.id.edit_userName);
        Password = findViewById(R.id.edit_password);
    }

    public void onClickRegister(View view) {
        String fname = Fname.getText().toString().trim();
        String lname = Lname.getText().toString().trim();
        String username = Username.getText().toString().trim();
        String password = Password.getText().toString().trim();

        if (fname.isEmpty() || lname.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }
            boolean inserted = db.insertUser(fname, lname, username, password);
            if (inserted) {
                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("Fname", fname);
                intent.putExtra("Lname", lname);
                intent.putExtra("Username", username);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Username already exists or insert failed. Try again.", Toast.LENGTH_SHORT).show();
            }
        }

    public void onClickLoginLink(View view) {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }
}







