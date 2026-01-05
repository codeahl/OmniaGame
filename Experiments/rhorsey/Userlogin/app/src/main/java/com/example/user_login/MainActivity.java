package com.example.user_login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button goToGetBtn = findViewById(R.id.ViewGET);
        Button goToLoginBtn = findViewById(R.id.ViewLOGIN);
        Button goToEditBtn = findViewById(R.id.ViewEDIT);

        goToGetBtn.setOnClickListener(this);
        goToLoginBtn.setOnClickListener(this);
        goToEditBtn.setOnClickListener(this);
    }
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ViewGET) {
            startActivity(new Intent(MainActivity.this, ViewRequest.class));
        } else if (id == R.id.ViewLOGIN) {
            startActivity(new Intent(MainActivity.this, Login.class));
        } else if (id == R.id.ViewEDIT) {
            startActivity(new Intent(MainActivity.this, Edit.class));
        }
    }
}