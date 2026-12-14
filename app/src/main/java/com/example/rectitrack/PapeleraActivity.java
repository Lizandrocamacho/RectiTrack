package com.example.rectitrack;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;
import java.util.List;

public class PapeleraActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout contenedorPapelera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_papelera);

        dbHelper = new DatabaseHelper(this);
        contenedorPapelera = findViewById(R.id.contenedorPapelera);
        cargarPapelera();
    }

    private void cargarPapelera() {
        contenedorPapelera.removeAllViews();
        List<String> motoresBorrados = dbHelper.obtenerMotoresPapelera();

        if (motoresBorrados.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("La papelera está vacía.");
            contenedorPapelera.addView(tvVacio);
        } else {
            for (String motor : motoresBorrados) {
                String codigo = motor.split(" \\| ")[0];

                TextView tvMotor = new TextView(this);
                tvMotor.setText("🗑️ " + motor + "\n(Toca para recuperar)");
                tvMotor.setTextSize(16);
                tvMotor.setPadding(0, 16, 0, 16);

                tvMotor.setOnClickListener(v -> {
                    if (dbHelper.restaurarMotor(codigo)) {
                        Toast.makeText(this, "Motor recuperado", Toast.LENGTH_SHORT).show();
                        cargarPapelera();
                    }
                });

                contenedorPapelera.addView(tvMotor);
            }
        }
    }
}