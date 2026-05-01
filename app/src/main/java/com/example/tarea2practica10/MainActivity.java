package com.example.tarea2practica10;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private Spinner spCity;
    private Button btnSave;
    private TextView tvSummary;
    private ImageView imgLogo;
    private SwitchCompat swSubscribe;

    private static final String STATE_NAME      = "STATE_NAME";
    private static final String STATE_EMAIL     = "STATE_EMAIL";
    private static final String STATE_CITY_POS  = "STATE_CITY_POS";
    private static final String STATE_SUMMARY   = "STATE_SUMMARY";
    private static final String STATE_SUBSCRIBE = "STATE_SUBSCRIBE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName      = findViewById(R.id.etName);
        etEmail     = findViewById(R.id.etEmail);
        spCity      = findViewById(R.id.spCity);
        btnSave     = findViewById(R.id.btnSave);
        tvSummary   = findViewById(R.id.tvSummary);
        imgLogo     = findViewById(R.id.imgLogo);
        swSubscribe = findViewById(R.id.swSubscribe);

        // 1) Spinner ciudades
        String[] ciudades = {"Guayaquil", "Quito", "Cuenca", "Manta"};
        ArrayAdapter<String> adp = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ciudades);
        adp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCity.setAdapter(adp);

        // 2) Restaurar estado tras rotación (Reto C)
        if (savedInstanceState != null) {
            etName.setText(savedInstanceState.getString(STATE_NAME, ""));
            etEmail.setText(savedInstanceState.getString(STATE_EMAIL, ""));
            spCity.setSelection(savedInstanceState.getInt(STATE_CITY_POS, 0));
            tvSummary.setText(savedInstanceState.getString(STATE_SUMMARY, ""));
            swSubscribe.setChecked(savedInstanceState.getBoolean(STATE_SUBSCRIBE, false));
        }

        // 3) Validación en vivo
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnSave.setEnabled(formIsValid());
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        etName.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);
        btnSave.setEnabled(formIsValid());

        // 4) Guardar y mostrar resumen
        btnSave.setOnClickListener(v -> {
            if (!formIsValid()) return;

            String name      = etName.getText().toString().trim();
            String email     = etEmail.getText().toString().trim();
            String city      = (String) spCity.getSelectedItem();
            boolean subscribed = swSubscribe.isChecked();

            // Reto A: ícono distinto si la ciudad es Guayaquil
            if ("Guayaquil".equals(city)) {
                imgLogo.setImageResource(R.drawable.imagen2);
            } else {
                imgLogo.setImageResource(R.drawable.imagen1);
            }

            // Reto B: estado del switch reflejado en el resumen
            String subStatus = subscribed ? "Sí" : "No";
            String resumen = "Nombre: " + name
                    + " · Correo: " + email
                    + " · Ciudad: " + city
                    + " · Suscrito: " + subStatus;
            tvSummary.setText(resumen);

            Toast.makeText(this, getString(R.string.msg_saved), Toast.LENGTH_SHORT).show();
        });
    }

    private boolean formIsValid() {
        String name  = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        boolean okName  = !name.isEmpty();
        boolean okEmail = Patterns.EMAIL_ADDRESS.matcher(email).matches();
        etName.setError(okName  ? null : getString(R.string.err_name));
        etEmail.setError(okEmail ? null : getString(R.string.err_email));
        return okName && okEmail;
    }

    // Reto C: persiste resumen y estado del switch al rotar pantalla
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_NAME,       etName.getText().toString());
        outState.putString(STATE_EMAIL,      etEmail.getText().toString());
        outState.putInt(STATE_CITY_POS,      spCity.getSelectedItemPosition());
        outState.putString(STATE_SUMMARY,    tvSummary.getText().toString());
        outState.putBoolean(STATE_SUBSCRIBE, swSubscribe.isChecked());
    }
}
