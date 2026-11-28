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

public class GestionFichasActivity extends AppCompatActivity {
    private LinearLayout contenedorEspecies;
    private Button btnAnadir;
    private SessionManager sessionManager;
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_fichas);

        sessionManager = new SessionManager(this);
        api = RetrofitClient.getClient().create(FlorAppApi.class);

        int rolId = sessionManager.obtenerRolId();
        if (rolId != 2) {
            Toast.makeText(this, "Acceso exclusivo para docentes", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        contenedorEspecies = findViewById(R.id.contenedorEspecies);
        btnAnadir = findViewById(R.id.btnAñadir);
        btnAnadir.setOnClickListener(v -> {
            Intent intent = new Intent(GestionFichasActivity.this, ABMFichasActivity.class);
            intent.putExtra("MODO", "CREAR");
            startActivity(intent);
        });

        NavbarManager.setupNavbar(this, "gestion");
    }
    @Override
    protected void onResume() {
        super.onResume();
        obtenerMisEspeciesBackend();
    }
    private void obtenerMisEspeciesBackend() {
        api.obtenerMisEspecies(sessionManager.obtenerHeaderAutorizacion()).enqueue(new Callback<List<Especie>>() {
            @Override
            public void onResponse(Call<List<Especie>> call, Response<List<Especie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarEspecies(response.body());
                } else {
                    Toast.makeText(GestionFichasActivity.this, "Error al cargar tus fichas (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<List<Especie>> call, Throwable t) {
                Toast.makeText(GestionFichasActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarEspecies(List<Especie> especies) {
        contenedorEspecies.removeAllViews();
        for (Especie especie : especies) {
            View vistaItem = getLayoutInflater().inflate(R.layout.item_ficha_gestion,contenedorEspecies, false);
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
            // continuar desde aca

            btnActualizar.setOnClickListener(v -> {
                Intent intent = new Intent(GestionFichasActivity.this, ABMFichasActivity.class);
                intent.putExtra("MODO", "ACTUALIZAR");
                intent.putExtra("ESPECIE_ID", especieId);
                intent.putExtra("NOMBRE_COMUN", nombreComun);
                intent.putExtra("NOMBRE_CIENTIFICO", nombreCientifico);
                intent.putExtra("DESCRIPCION", descripcion);
                startActivity(intent);
            });
            btnBorrar.setOnClickListener(v -> eliminarEspecieBackend(especieId));
            contenedorEspecies.addView(vistaItem);
        }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void eliminarEspecieBackend(int idEspecie) {
        String token = sessionManager.obtenerToken();

        new Thread(() -> {
            try {
                URL url = new URL(RetrofitClient.getBaseUrl() + "api/flora/especies/" + idEspecie + "/");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Authorization", "Bearer " + token);

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200 || responseCode == 204) {
                        Toast.makeText(this, "Ficha eliminada con éxito", Toast.LENGTH_SHORT).show();
                        obtenerMisEspeciesBackend();
                    } else {
                        Toast.makeText(this, "Error al eliminar la ficha", Toast.LENGTH_SHORT).show();
                    }
                });
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}