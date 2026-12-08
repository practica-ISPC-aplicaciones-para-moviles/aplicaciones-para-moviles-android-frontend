package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GestionUsuariosAdminActivity extends AppCompatActivity {
    private LinearLayout contenedorUsuarios;
    private Button btnAnadirUsuario, btnUsuarios, btnFichas;
    private SessionManager sessionManager;
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_usuarios_admin);

        sessionManager = new SessionManager(this);
        api = RetrofitClient.getClient().create(FlorAppApi.class);

        int rolId = sessionManager.obtenerRolId();
        if (rolId != 1) {
            Toast.makeText(this, "Acceso exclusivo para administradores", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        contenedorUsuarios = findViewById(R.id.contenedorUsuarios);
        btnAnadirUsuario = findViewById(R.id.btnAnadirUsuario);
        btnUsuarios = findViewById(R.id.btnUsuarios);
        btnFichas = findViewById(R.id.btnFichas);

        // Al presionar el botón Fichas, volvemos al panel de gestión de plantas
        btnFichas.setOnClickListener(v -> {
            Intent intent = new Intent(GestionUsuariosAdminActivity.this, GestionFichasAdminActivity.class);
            startActivity(intent);
            finish();
        });

        btnAnadirUsuario.setOnClickListener(v -> {
            Intent intent = new Intent(GestionUsuariosAdminActivity.this, ABMUsuariosActivity.class);
            intent.putExtra("MODO", "CREAR");
            startActivity(intent);
        });

        NavbarManager.setupNavbar(this, "gestion");
    }
    @Override
    protected void onResume() {
        super.onResume();
        obtenerTodosLosUsuariosBackend();
    }

    private void obtenerTodosLosUsuariosBackend() {
        api.obtenerUsuarios(sessionManager.obtenerHeaderAutorizacion()).enqueue(new Callback<List<Usuario>>() {
            //api.obtenerUsuarios(sessionManager.obtenerHeaderAutorizacion()).enqueue(new Callback>>() asi aparece en la ayuda, revisar
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarUsuariosEnPantalla(response.body());
                }  else {
                    Toast.makeText(GestionUsuariosAdminActivity.this, "Error al cargar usuarios (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                Toast.makeText(GestionUsuariosAdminActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarUsuariosEnPantalla(List<Usuario> usuarios) {
        contenedorUsuarios.removeAllViews();
        for (Usuario usuario : usuarios) {
            View vistaItem = getLayoutInflater().inflate(R.layout.item_usuario_gestion, contenedorUsuarios, false);
            TextView tvRolUsuario = vistaItem.findViewById(R.id.tvRolUsuario);
            TextView tvNombreUsuario = vistaItem.findViewById(R.id.tvNombreUsuario);
            TextView tvEmailUsuario = vistaItem.findViewById(R.id.tvEmailUsuario);
            Button btnActualizar = vistaItem.findViewById(R.id.btnActualizarUsuario);
            Button btnBorrar = vistaItem.findViewById(R.id.btnBorrarUsuario);

            tvRolUsuario.setText(usuario.getRolNombre() != null ? usuario.getRolNombre() : "Usuario");
            tvNombreUsuario.setText(usuario.getNombre() + " " + usuario.getApellido());
            tvEmailUsuario.setText(usuario.getEmail());

            btnActualizar.setOnClickListener(v -> {
                Intent intent = new Intent(GestionUsuariosAdminActivity.this, ABMUsuariosActivity.class);
                intent.putExtra("MODO", "ACTUALIZAR");
                intent.putExtra("USUARIO_ID", usuario.getId());
                intent.putExtra("NOMBRE", usuario.getNombre());
                intent.putExtra("APELLIDO", usuario.getApellido());
                intent.putExtra("EMAIL", usuario.getEmail());
                startActivity(intent);
            });

            btnBorrar.setOnClickListener(v -> eliminarUsuarioBackend(usuario.getId()));
            contenedorUsuarios.addView(vistaItem);
        }
    }
    private void eliminarUsuarioBackend(int idUsuario) {
        api.eliminarUsuario(sessionManager.obtenerHeaderAutorizacion(), idUsuario).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(GestionUsuariosAdminActivity.this, "Usuario eliminado correctamente", Toast.LENGTH_SHORT).show();
                    obtenerTodosLosUsuariosBackend();
                } else {
                    Toast.makeText(GestionUsuariosAdminActivity.this, "Error al eliminar el usuario", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(GestionUsuariosAdminActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();

            }
        });
    }
}