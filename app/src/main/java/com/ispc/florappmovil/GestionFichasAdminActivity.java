package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.Especie;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GestionFichasAdminActivity extends AppCompatActivity {
    private LinearLayout contenedorEspecies;
    private Button btnAnadir, btnUsuarios, btnFichas;
    private SessionManager sessionManager;
    private FlorAppApi api;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_fichas_admin);

        sessionManager = new SessionManager(this);
        api = RetrofitClient.getClient().create(FlorAppApi.class);

        int rolId = sessionManager.obtenerRolId();
        if (rolId != 1) {
            Toast.makeText(this, "Acceso exclusivo para administradores", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        contenedorEspecies = findViewById(R.id.contenedorEspecies);
        btnAnadir = findViewById(R.id.btnAñadir);
        btnUsuarios = findViewById(R.id.btnUsuarios);
        btnFichas = findViewById(R.id.btnFichas);

        btnUsuarios.setOnClickListener(v -> {
            Intent intent = new Intent(GestionFichasAdminActivity.this, GestionUsuariosAdminActivity.class);
            startActivity(intent);
            finish();
        });

        btnAnadir.setOnClickListener(v -> {
            Intent intent = new Intent(GestionFichasAdminActivity.this, ABMFichasActivity.class);
            intent.putExtra("MODO", "CREAR");
            startActivity(intent);
        });

        NavbarManager.setupNavbar(this, "gestion");
    }
    @Override
    protected void onResume() {
        super.onResume();
        obtenerTodasLasEspeciesBackend();
    }
    private void obtenerTodasLasEspeciesBackend() {
        api.obtenerEspecies().enqueue(new Callback<List<Especie>>() {
            @Override
            public void onResponse(Call<List<Especie>> call, Response<List<Especie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarEspeciesEnPantalla(response.body());
                } else {
                    Toast.makeText(GestionFichasAdminActivity.this, "Error al cargar fichas (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<Especie>> call, Throwable t) {
                Toast.makeText(GestionFichasAdminActivity.this, "Error de red: comproba tu conexion",Toast.LENGTH_LONG).show();
            }
        });
    }
    private void mostrarEspeciesEnPantalla(List<Especie> especies) {
        contenedorEspecies.removeAllViews();
        for (Especie especie : especies) {
            View vistaItem = getLayoutInflater().inflate(R.layout.item_ficha_gestion, contenedorEspecies, false);
            ImageView imgPlanta = vistaItem.findViewById(R.id.imgPlanta);
            TextView tvNombreComun = vistaItem.findViewById(R.id.tvNombreComun);
            TextView tvCategoria = vistaItem.findViewById(R.id.tvCategoria);
            Button btnActualizar = vistaItem.findViewById(R.id.btnActualizar);
            Button btnBorrar = vistaItem.findViewById(R.id.btnBorrar);

            tvNombreComun.setText(especie.getNombreComun());
            String nombreCat = especie.getCategoriaDetalle() != null ? especie.getCategoriaDetalle().getCategoria() : "";
            tvCategoria.setText(nombreCat);

            String urlImagen = (especie.getImagenes() != null && !especie.getImagenes().isEmpty()) ?
                    especie.getImagenes().get(0).getUrl() : "";
            if (!urlImagen.isEmpty()) {
                Glide.with(this).load(urlImagen).placeholder(R.drawable.ic_launcher_foreground).into(imgPlanta);
            }

            btnActualizar.setOnClickListener(v -> {
                Intent intent = new Intent(GestionFichasAdminActivity.this, ABMFichasActivity.class);
                intent.putExtra("MODO", "ACTUALIZAR");
                intent.putExtra("ESPECIE_ID", especie.getId());
                intent.putExtra("NOMBRE_COMUN", especie.getNombreComun());
                intent.putExtra("NOMBRE_CIENTIFICO", especie.getNombreCientifico());
                intent.putExtra("DESCRIPCION", especie.getDescripcion());
                startActivity(intent);
            });

            btnBorrar.setOnClickListener(v -> eliminarEspecieBackend(especie.getId()));
            contenedorEspecies.addView(vistaItem);
        }
    }

    private void eliminarEspecieBackend(int idEspecie) {
            api.eliminarEspecie(sessionManager.obtenerHeaderAutorizacion(), idEspecie).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(GestionFichasAdminActivity.this, "Ficha eliminada por el administrador", Toast.LENGTH_SHORT).show();
                        obtenerTodasLasEspeciesBackend();
                    } else {
                        Toast.makeText(GestionFichasAdminActivity.this, "Error al eliminar la ficha", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(GestionFichasAdminActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();
                }
            });
        }
    }
