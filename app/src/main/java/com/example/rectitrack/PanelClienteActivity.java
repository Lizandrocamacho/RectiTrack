package com.example.rectitrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;
import java.util.List;

public class PanelClienteActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout contenedorMotores;
    private String emailClienteActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel_cliente);

        dbHelper = new DatabaseHelper(this);
        contenedorMotores = findViewById(R.id.contenedorMotoresCliente);

        // Obtenemos el correo del usuario logueado
        SharedPreferences sesion = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
        emailClienteActual = sesion.getString("email_logueado", "cliente@test.com");

        Button btnIngresar = findViewById(R.id.btnIngresarProducto);
        ImageView btnPapelera = findViewById(R.id.btnPapelera);

        btnIngresar.setOnClickListener(v -> {
            LayoutInflater inflater = getLayoutInflater();
            android.view.View dialogView = inflater.inflate(R.layout.dialog_ingresar_id, null);
            EditText etIdMotor = dialogView.findViewById(R.id.etIdMotorDialog);

            new AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setPositiveButton("Vincular", (dialog, which) -> {
                        String codigo = etIdMotor.getText().toString().trim().toUpperCase();
                        if (codigo.isEmpty()) return;

                        String infoMotor = dbHelper.buscarMotorPorCodigo(codigo);
                        if (infoMotor != null) {
                            if (dbHelper.vincularMotorACliente(emailClienteActual, codigo)) {
                                Toast.makeText(this, "¡Motor vinculado!", Toast.LENGTH_SHORT).show();
                                cargarMotoresCliente();
                            }
                        } else {
                            Toast.makeText(this, "El motor no existe o está pausado", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnPapelera.setOnClickListener(v -> {
            startActivity(new Intent(PanelClienteActivity.this, PapeleraActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarMotoresCliente();
    }

    private void cargarMotoresCliente() {
        contenedorMotores.removeAllViews();
        // Solo cargamos los motores vinculados al correo de ESTE cliente
        List<String> misMotoresIds = dbHelper.obtenerMotoresDeCliente(emailClienteActual);

        if (misMotoresIds.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No has vinculado ningún motor.");
            contenedorMotores.addView(tvVacio);
            return;
        }

        for (String id : misMotoresIds) {
            String infoMotor = dbHelper.buscarMotorPorCodigo(id);

            if (infoMotor != null) {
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
                tvMotor.setText(infoMotor);
                tvMotor.setTextSize(14);
                tvMotor.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                tarjeta.addView(tvMotor);

                ImageView btnBorrarTarjeta = new ImageView(this);
                btnBorrarTarjeta.setImageResource(android.R.drawable.ic_menu_delete);
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(80, 80);
                btnParams.setMargins(16, 0, 0, 0);
                btnBorrarTarjeta.setLayoutParams(btnParams);

                // Desvinculamos solo para este cliente
                btnBorrarTarjeta.setOnClickListener(v -> {
                    if (dbHelper.desvincularMotor(emailClienteActual, id)) {
                        Toast.makeText(this, "Quitado de tu lista", Toast.LENGTH_SHORT).show();
                        cargarMotoresCliente();
                    }
                });
                tarjeta.addView(btnBorrarTarjeta);

                contenedorMotores.addView(tarjeta);
            }
        }
    }
}