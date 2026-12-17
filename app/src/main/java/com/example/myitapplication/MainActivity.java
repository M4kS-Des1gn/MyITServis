package com.example.myitapplication;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        bindDevice(R.id.card_computer, R.id.image_computer, R.string.computer);
        bindDevice(R.id.card_phone, R.id.image_phone, R.string.phone);
        bindDevice(R.id.card_printer, R.id.image_printer, R.string.printer);
    }

    private void bindDevice(int card, int image, int label) {
        android.view.View.OnClickListener open = v -> {
            Intent intent = new Intent(this, RezervacijaActivity.class);
            intent.putExtra(RezervacijaActivity.EXTRA_DEVICE, getString(label));
            startActivity(intent);
        };
        findViewById(card).setOnClickListener(open);
        findViewById(image).setOnClickListener(open);
    }
}

