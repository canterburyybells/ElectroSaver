package com.example.electrosaver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About ElectroSaver");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvGithubLink = findViewById(R.id.tvGithubLink);
        tvGithubLink.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/yourusername/ElectroSaver"));
            startActivity(browserIntent);
        });
        NavHelper.setupBottomNav(this, 3);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}