package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ABMUsuariosActivity extends AppCompatActivity {
    private TextView tvGestionUsuarios;
    private EditText etNombre, etApellido, etEmail, etContrasena;
    private Spinner spinnerRoles;
    private Button btnGuardar;
    private String modo = "CREAR";
    private int usuarioId = -1;

    private final List<String> listaRolesNombre = new ArrayList<>();
    private final List<Integer> listaRolesId = new ArrayList<>();
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_abm_usuarios);

        api = RetrofitClient.getClient().create(FlorAppApi.class);

        validarRolUsuario();
        vincularVistas();
        configurarModoPantalla();
        obtenerRolesBackend();
        configurarListeners();
    }

    private void validarRolUsuario() {
        int rolId = new SessionManager(this).obtenerRolId();
        if (rolId != 1) { // Solo administradores pueden gestionar usuarios
            Toast.makeText(this, "Acceso exclusivo para administradores", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void vincularVistas() {
        tvGestionUsuarios = findViewById(R.id.tvGestionUsuarios);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etEmail = findViewById(R.id.etEmail);
        etContrasena = findViewById(R.id.etContrasena);
        spinnerRoles = findViewById(R.id.spinnerRoles);
        btnGuardar = findViewById(R.id.btnGuardar);
    }

    private void configurarModoPantalla() {
        if (getIntent() != null && getIntent().hasExtra("MODO")) {
            modo = getIntent().getStringExtra("MODO");
        }
        if ("ACTUALIZAR".equals(modo)) {
            tvGestionUsuarios.setText("Actualizar usuario");
            btnGuardar.setText("Actualizar");
            usuarioId = getIntent().getIntExtra("USUARIO_ID", -1);
            etNombre.setText(getIntent().getStringExtra("NOMBRE"));
            etApellido.setText(getIntent().getStringExtra("APELLIDO"));
            etEmail.setText(getIntent().getStringExtra("EMAIL"));
            // Opcional: si actualiza, la contraseña puede dejarse vacía o modificarse opcionalmente
            etContrasena.setHint("Dejar en blanco para mantener contraseña");
        } else {
            tvGestionUsuarios.setText("Agregar usuario");
            btnGuardar.setText("Guardar");
        }
    }

    private void configurarListeners() {
        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> validarYGuardar());
    }

    private void validarYGuardar() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        // 1\. Validaciones de presencia
        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            etNombre.requestFocus();
            return;
        }
        if (apellido.isEmpty()) {
            etApellido.setError("El apellido es obligatorio");
            etApellido.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("El correo electronico es obligatorio");
            etEmail.requestFocus();
            return;
        }

        // 2\. Límites y formato según Django models.py y serializers.py
        if (nombre.length() >100) {
            etNombre.setError("El nombre no puede superar los 100 caracteres");
            etNombre.requestFocus();
            return;
        }
        if (apellido.length() > 100) {
            etApellido.setError("El apellido no puede superar los 100 caracteres");
            etApellido.requestFocus();
            return;
        }
        if (etEmail.length() > 254 || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un correo electronico valido (maximo 254 caracteres)");
            etEmail.requestFocus();
            return;
        }

        // 3\. Reglas de contraseña
        if ("CREAR".equals(modo)) {
            if (contrasena.isEmpty()) {
                etContrasena.setError("La contraseña es obligatoria para un nuevo usuario");
                etContrasena.requestFocus();
                return;
            }
            if (contrasena.length() < 8) {
                etContrasena.setError("La contraseña debe contener al menos 8 caracteres");
                etContrasena.requestFocus();
                return;
            }
        } else if (!contrasena.isEmpty() && contrasena.length() < 8) {
            etContrasena.setError("Si modifica la contraseña, debe tener al menos 8 caracteres");
            etContrasena.requestFocus();
            return;
        }
        if (listaRolesId.isEmpty() || spinnerRoles.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Selecciona un tipo de perfil valido", Toast.LENGTH_SHORT).show();
            return;
        }

        int rolIdSeleccionado = listaRolesId.get(spinnerRoles.getSelectedItemPosition());
        SessionManager session = new SessionManager(this);

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setEmail(email);
        usuario.setRol(rolIdSeleccionado);
        if (!contrasena.isEmpty()) {
            usuario.setContrasena(contrasena);
        }

        btnGuardar.setEnabled(false);
        String token = session.obtenerHeaderAutorizacion();

        Call<Usuario> call = "ACTUALIZAR".equals(modo)?
                api.actualizarUsuario(token, usuarioId, usuario) :
                api.registrarUsuario(usuario);

        call.enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                btnGuardar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ABMUsuariosActivity.this, "Usuario guardado correctamente!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ABMUsuariosActivity.this, "Error al guardar (Codigo: " + response.code() + ")", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                btnGuardar.setEnabled(true);
                Toast.makeText(ABMUsuariosActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void obtenerRolesBackend() {
        SessionManager session = new SessionManager(this);
        api.obtenerRoles(session.obtenerHeaderAutorizacion()).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaRolesNombre.clear();
                    listaRolesId.clear();
                    for (Map<String, Object> rol : response.body()) {
                        String nombre = String.valueOf(rol.get("nombre_rol"));
                        Number idNum = (Number) rol.get("id");
                        if (idNum != null) {
                            listaRolesNombre.add(nombre);
                            listaRolesId.add(idNum.intValue());
                        }
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(ABMUsuariosActivity.this,
                        android.R.layout.simple_spinner_item, listaRolesNombre);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerRoles.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(ABMUsuariosActivity.this, "Error al cargar roles", Toast.LENGTH_SHORT).show();
            }
        });
    }
}