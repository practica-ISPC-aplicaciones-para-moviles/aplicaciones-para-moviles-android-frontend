package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.ContactoRequest;
import com.ispc.florappmovil.util.ContactoValidador;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContactoActivity extends AppCompatActivity {
    private EditText etNombre;
    private EditText etEmail;
    private EditText etMensaje;
    private Button btnEnviarContacto;
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);

        api = RetrofitClient.getClient().create(FlorAppApi.class);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etMensaje = findViewById(R.id.etMensaje);
        btnEnviarContacto = findViewById(R.id.btnEnviarContacto);

        btnEnviarContacto.setOnClickListener(v -> validarYEnviarFormulario());

        NavbarManager.setupNavbar(this, "contacto");
    }
    private void validarYEnviarFormulario() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mensaje = etMensaje.getText().toString().trim();

        // 1\. Validación de nombre (regla unitaria ContactoValidador)
        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            etNombre.requestFocus();
            return;
        }
        if (!ContactoValidador.esNombreValido(nombre)) {
            etNombre.setError("Ingrese un nombre valido (3 a 30 letras, sin numeros ni simbolos)");
            etNombre.requestFocus();
            return;
        }

        // 2\. Validación de formato de email
        if (email.isEmpty()) {
            etEmail.setError("El correo electronico es obligatorio");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un formato de correo electronico valido");
            etEmail.requestFocus();
            return;
        }

        // 3\. Validación de contenido y longitud de mensaje

        if (mensaje.isEmpty()) {
            etMensaje.setError("El mensaje no puede estar vacio");
            etMensaje.requestFocus();
            return;
        }

        if (mensaje.length() < 10) {
            etMensaje.setError("El mensaje debe contener al menos 10 caracteres");
            etMensaje.requestFocus();
            return;
        }

        // Superadas las validaciones defensivas, se envía la consulta

        btnEnviarContacto.setEnabled(false);
        ContactoRequest contacto = new ContactoRequest(nombre, email, mensaje);

        api.enviarContacto(contacto).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                btnEnviarContacto.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ContactoActivity.this, "Consulta enviada con exito",Toast.LENGTH_LONG).show();
                    etNombre.setText("");
                    etEmail.setText("");
                    etMensaje.setText("");
                    etNombre.clearFocus();
                    etEmail.clearFocus();
                    etMensaje.clearFocus();
                } else {
                    Toast.makeText(ContactoActivity.this, "Error del servidor (" + response.code() + ")", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                btnEnviarContacto.setEnabled(true);
                Toast.makeText(ContactoActivity.this, "Error de red: Comproba tu conexion", Toast.LENGTH_LONG).show();
            }
        });
    }
}