package com.example.finalproject.controllers;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.finalproject.R;

public class Info extends AppCompatActivity implements View.OnClickListener {
    Button backToSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_info);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            backToSettings=findViewById(R.id.backToSettings);
            backToSettings.setOnClickListener(this);
            return insets;
        });
    }

    @Override
    public void onClick(View view) {
        if (view == backToSettings){
            Intent intent=new Intent(this, Settings.class);
            startActivity(intent);
        }
    }
}