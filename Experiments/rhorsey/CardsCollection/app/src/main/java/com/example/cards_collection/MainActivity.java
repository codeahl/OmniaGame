package com.example.cards_collection;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button goToGetBtn = findViewById(R.id.gotoGET);
        Button goToPostBtn = findViewById(R.id.gotoPOST);
        Button goToPutBtn = findViewById(R.id.gotoPUT);
        Button goToDelBtn = findViewById(R.id.gotoDEL);

        goToGetBtn.setOnClickListener(this);
        goToPostBtn.setOnClickListener(this);
        goToPutBtn.setOnClickListener(this);
        goToDelBtn.setOnClickListener(this);
    }

    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.gotoGET) {
            startActivity(new Intent(this, GetCardsActivity.class));
        } else if (id == R.id.gotoPOST) {
            startActivity(new Intent(this, PostCardsActivity.class));
        } else if (id == R.id.gotoPUT) {
            startActivity(new Intent(this, PutCardsActivity.class));
        } else if (id == R.id.gotoDEL) {
            startActivity(new Intent(this, DeleteCardsActivity.class));
        }
    }
}