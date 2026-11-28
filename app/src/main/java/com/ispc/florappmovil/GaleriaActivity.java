package com.ispc.florappmovil;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.Categoria;
import com.ispc.florappmovil.models.Especie;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class GaleriaActivity extends AppCompatActivity {
    private LinearLayout contenedorEspecies;
    private Spinner spinnerCategorias;
    private final List<String> listaCategorias = new ArrayList<>();
    private final List<Especie> todasLasEspecies = new ArrayList<>();
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_galeria);

        api = RetrofitClient.getClient().create(FlorAppApi.class);

        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        contenedorEspecies = findViewById(R.id.contenedorEspecies);

        spinnerCategorias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!listaCategorias.isEmpty()) {
                    filtrarYMostrarEspecies(listaCategorias.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        NavbarManager.setupNavbar(this, "fichas");

        // Al precionar Atrás en la Galería: preguntar antes de salir
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarSalida();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        obtenerCategoriasBackend();
        obtenerEspeciesBackend();
    }

    private void obtenerCategoriasBackend(){
        api.obtenerCategorias().enqueue(new Callback<List<Categoria>>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaCategorias.clear();
                    listaCategorias.add("Todas las categorias");
                    for (Categoria cat : response.body()) {
                        if (cat.getCategoria() != null && !cat.getCategoria().isEmpty()) {
                            listaCategorias.add(cat.getCategoria());
                        }
                    }
                    actualizarSpinner();
                }
            }

            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {
                Toast.makeText(GaleriaActivity.this, "Error al cargar categorias", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,listaCategorias
        );
        spinnerCategorias.setAdapter(adapter);
    }

    private void obtenerEspeciesBackend() {
        api.obtenerEspecies().enqueue(new Callback<List<Especie>>() {
            @Override
            public void onResponse(Call<List<Especie>> call, Response<List<Especie>> response) {
                if (response.isSuccessful() && response.body() != null){
                    todasLasEspecies.clear();
                    todasLasEspecies.addAll(response.body());

                    String categoriaSeleccionada = spinnerCategorias.getSelectedItem() != null ?
                            spinnerCategorias.getSelectedItem().toString() : "Todas las categorias";
                    filtrarYMostrarEspecies(categoriaSeleccionada);
                } else {
                    Toast.makeText(GaleriaActivity.this, "Error del servidor (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Especie>> call, Throwable t) {
                Toast.makeText(GaleriaActivity.this, "Error de red: Comproba tu conexion" , Toast.LENGTH_LONG).show();
            }
        });
    }

    private void filtrarYMostrarEspecies(String categoriaFiltro) {
        contenedorEspecies.removeAllViews();
        int contador = 0;

        for (Especie esp : todasLasEspecies) {
            String catEspecie = esp.getCategoriaDetalle() != null && esp.getCategoriaDetalle().getCategoria() != null ?
                    esp.getCategoriaDetalle().getCategoria() : "";

            boolean mostrarTodas = "Todas las categorias".equals(categoriaFiltro);
            boolean coincide = catEspecie.equalsIgnoreCase(categoriaFiltro);

            if (mostrarTodas || coincide) {
                crearTarjetaEspecie(esp);
                contador++;
            }
        }

        if (contador == 0) {
            TextView tvSinEspecies = new TextView(this);
            tvSinEspecies.setText("Esta categoria no cuenta con fichas cargadas");
            tvSinEspecies.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tvSinEspecies.setTextColor(getResources().getColor(R.color.gris,null));
            tvSinEspecies.setTextSize(14);
            tvSinEspecies.setPadding(32,64,32,32);
            contenedorEspecies.addView(tvSinEspecies);
        }
    }

    private void crearTarjetaEspecie(Especie especie) {
        View ficha = getLayoutInflater().inflate(R.layout.item_ficha, contenedorEspecies, false);
        ImageView img = ficha.findViewById(R.id.imgPlanta);
        TextView tvDescripcion = ficha.findViewById(R.id.tvDescripcion);
        TextView tvNombreComun = ficha.findViewById(R.id.tvNombreComun);
        TextView tvNombreCientifico = ficha.findViewById(R.id.tvNombreCientifico);
        TextView tvCategoria = ficha.findViewById(R.id.tvCategoria);

        tvDescripcion.setText(especie.getDescripcion() != null ? especie.getDescripcion() : "");
        tvNombreComun.setText(especie.getNombreComun() != null ? especie.getNombreComun() : "");
        tvNombreCientifico.setText(especie.getNombreCientifico() != null ? especie.getNombreCientifico() : "");

        String catNombre = especie.getCategoriaDetalle() != null ? especie.getCategoriaDetalle().getCategoria() : "";
        tvCategoria.setText(catNombre);

        String urlImagen = "";
        if (especie.getImagenes() != null && !especie.getImagenes().isEmpty()) {
            urlImagen = especie.getImagenes().get(0).getUrl();
        }

        if (urlImagen != null && !urlImagen.isEmpty()) {
            Glide.with(this)
                    .load(urlImagen)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(img);
        } else {
            img.setImageResource(R.drawable.ic_launcher_foreground);
        }

        ficha.setOnClickListener(v -> {
            if (tvDescripcion.getVisibility() ==View.GONE) {
                tvDescripcion.setVisibility(View.VISIBLE);
                img.setVisibility(View.GONE);
                tvCategoria.setVisibility(View.GONE);
            } else {
                tvDescripcion.setVisibility(View.GONE);
                tvCategoria.setVisibility(View.VISIBLE);
                img.setVisibility(View.VISIBLE);
            }
        });

        contenedorEspecies.addView(ficha);
    }
    // Modal al tocar Atrás: Aceptar vuelve a Ingreso; Cancelar se queda en la Galería
    private void confirmarSalida() {
        SessionManager sesion = new SessionManager(this);
        boolean haySesion = sesion.haySesion();

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.modal_salir);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitulo = dialog.findViewById(R.id.tvModalSalirTitulo);
        Button btnAceptar = dialog.findViewById(R.id.btnModalSalirAceptar);
        Button btnCancelar = dialog.findViewById(R.id.btnModalSalirCancelar);

        tvTitulo.setText(haySesion ? "¿Deseás cerrar sesión?" : "¿Deseás salir?");

        btnAceptar.setOnClickListener(v -> {
            dialog.dismiss();
            if (haySesion) {
                sesion.cerrarSesion();
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            }
            Intent intent = new Intent(this, IngresoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

        // Mismo ancho siempre (80% de la pantalla), sin importar el largo del texto
        if (dialog.getWindow() != null) {
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.80);
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}