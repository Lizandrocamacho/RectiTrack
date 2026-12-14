package com.example.rectitrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PanelTallerActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout contenedorMotores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel_taller);

        dbHelper = new DatabaseHelper(this);
        contenedorMotores = findViewById(R.id.contenedorMotores);
        Button btnAgregarMotor = findViewById(R.id.btnAgregarMotor);
        ImageView btnPapeleraTaller = findViewById(R.id.btnPapeleraTaller);

        btnAgregarMotor.setOnClickListener(v -> {
            startActivity(new Intent(PanelTallerActivity.this, AltaProductoActivity.class));
        });

        // Ir a la papelera desde el taller
        btnPapeleraTaller.setOnClickListener(v -> {
            startActivity(new Intent(PanelTallerActivity.this, PapeleraActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarMotores();
    }

    private void cargarMotores() {
        contenedorMotores.removeAllViews();
        List<String> motores = dbHelper.obtenerTodosLosMotores();

        if (motores.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No hay motores registrados.");
            contenedorMotores.addView(tvVacio);
        } else {
            for (String motorInfo : motores) {
                String codigo = motorInfo.split(" \\| ")[0];

                LinearLayout tarjeta = new LinearLayout(this);
                tarjeta.setOrientation(LinearLayout.HORIZONTAL);
                tarjeta.setBackgroundColor(getResources().getColor(android.R.color.white));
                tarjeta.setPadding(16, 16, 16, 16);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 16);
                tarjeta.setLayoutParams(params);
                tarjeta.setElevation(8f);

                TextView tvMotor = new TextView(this);
                tvMotor.setText(motorInfo);
                tvMotor.setTextSize(14);
                tvMotor.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                tarjeta.addView(tvMotor);

                ImageView btnBorrar = new ImageView(this);
                btnBorrar.setImageResource(android.R.drawable.ic_menu_delete);
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(80, 80);
                btnParams.setMargins(16, 0, 0, 0);
                btnBorrar.setLayoutParams(btnParams);

                // BORRADO PARA EL TALLER (Envía a la papelera en la BD)
                btnBorrar.setOnClickListener(v -> {
                    String fechaBorrado = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                    if (dbHelper.moverAPapelera(codigo, fechaBorrado)) {
                        Toast.makeText(this, "Motor enviado a la papelera", Toast.LENGTH_SHORT).show();
                        cargarMotores();
                    }
                });
                tarjeta.addView(btnBorrar);

                contenedorMotores.addView(tarjeta);
            }
        }
    }
}