package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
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
import com.ispc.florappmovil.models.ImagenEspecie;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ABMFichasActivity extends AppCompatActivity {

    private TextView tvGestionFichas;
    private EditText etNombreComun, etNombreCientifico, etDescripcion, etImagenes;
    private Spinner spinnerCategorias;
    private Button btnGuardar;
    private LinearLayout contenedorImagenesDinamicas;
    private String modo = "CREAR";
    private int especieId = -1;

    private final List<String> listaCategorias = new ArrayList<>();
    private final List<Integer> listaCategoriasId = new ArrayList<>();
    private final List<String> listaUrlsImagenes = new ArrayList<>();
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_abm_fichas);

        api = RetrofitClient.getClient().create(FlorAppApi.class);

        validarRolUsuario();
        vincularVistas();
        configurarModoPantalla();
        obtenerCategoriasBackend();
        configurarListeners();
    }

    private void validarRolUsuario() {
        int rolId = new SessionManager(this).obtenerRolId();
        if (rolId != 1 && rolId != 2) {
            Toast.makeText(this, "No tenés permisos para acceder a esta sección", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void vincularVistas() {
        tvGestionFichas = findViewById(R.id.tvGestionFichas);
        etNombreComun = findViewById(R.id.etNombreComun);
        etNombreCientifico = findViewById(R.id.etNombreCientifico);
        etDescripcion = findViewById(R.id.etDescripcion);
        etImagenes = findViewById(R.id.etImagenes);
        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        btnGuardar = findViewById(R.id.btnGuardar);
        contenedorImagenesDinamicas = findViewById(R.id.contenedorImagenesDinamicas);
    }

    private void configurarModoPantalla() {
        if (getIntent() != null && getIntent().hasExtra("MODO")) {
            modo = getIntent().getStringExtra("MODO");
        }
        if ("ACTUALIZAR".equals(modo)) {
            tvGestionFichas.setText("Actualizar ficha");
            btnGuardar.setText("Actualizar");
            especieId = getIntent().getIntExtra("ESPECIE_ID", -1);
            etNombreComun.setText(getIntent().getStringExtra("NOMBRE_COMUN"));
            etNombreCientifico.setText(getIntent().getStringExtra("NOMBRE_CIENTIFICO"));
            etDescripcion.setText(getIntent().getStringExtra("DESCRIPCION"));
        } else {
            tvGestionFichas.setText("Agregar ficha");
            btnGuardar.setText("Guardar");
        }
    }
    private void configurarListeners() {
        findViewById(R.id.btnConfirmacion).setOnClickListener(v -> {
            String url = etImagenes.getText().toString().trim();
            if (!url.isEmpty()) {
                listaUrlsImagenes.add(url);
                agregarVistaImagenDinamica(url);
                etImagenes.setText("");
            } else {
                Toast.makeText(this, "Ingresá un link de imagen válido", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> validarYGuardar());
    }
    private void validarYGuardar() {
        String nombreComun = etNombreComun.getText().toString().trim();
        String nombreCientifico = etNombreCientifico.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (nombreComun.isEmpty() || nombreCientifico.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }
        if (listaCategoriasId.isEmpty() || spinnerCategorias.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Selecciona una categoría válida", Toast.LENGTH_SHORT).show();
            return;
        }

        // Si el usuario pegó un link en el campo pero no presionó btnConfirmacion, lo agregamos igual
        String urlPendiente = etImagenes.getText().toString().trim();
        if (!urlPendiente.isEmpty() && !listaUrlsImagenes.contains(urlPendiente)) {
            listaUrlsImagenes.add(urlPendiente);
            etImagenes.setText("");
        }

        int categoriaId = listaCategoriasId.get(spinnerCategorias.getSelectedItemPosition());
        SessionManager session = new SessionManager(this);

        List<ImagenEspecie> imagenes = new ArrayList<>();
        for (String urlImg : listaUrlsImagenes) {
            imagenes.add(new ImagenEspecie(urlImg));
        }

        Especie especie = new Especie(nombreComun, nombreCientifico, descripcion, categoriaId, session.obtenerUsuarioId(), imagenes);
        btnGuardar.setEnabled(false);

        String token = session.obtenerHeaderAutorizacion();
        Call<Especie> call = "ACTUALIZAR".equals(modo) ?
                api.actualizarEspecie(token, especieId, especie) :
                api.crearEspecie(token, especie);

        call.enqueue(new Callback<Especie>() {
            @Override
            public void onResponse(Call<Especie> call, Response<Especie> response) {
                btnGuardar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ABMFichasActivity.this, "Ficha guardada con exito", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ABMFichasActivity.this, "Error al guardar (Codigo: " + response.code() + ")", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Especie> call, Throwable t) {
                btnGuardar.setEnabled(true);
                Toast.makeText(ABMFichasActivity.this, "Error de red: comproba tu conexion", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void obtenerCategoriasBackend() {
        api.obtenerCategorias().enqueue(new Callback<List<Categoria>>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaCategorias.clear();
                    listaCategoriasId.clear();
                    for (Categoria cat : response.body()) {
                        listaCategorias.add(cat.getCategoria());
                        listaCategoriasId.add(cat.getId());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(ABMFichasActivity.this, android.R.layout.simple_spinner_item, listaCategorias);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerCategorias.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {
                Toast.makeText(ABMFichasActivity.this, "Error al cargar categorias", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void agregarVistaImagenDinamica(String urlImagen) {
        View vistaItem = getLayoutInflater().inflate(R.layout.item_imagen_gestion, contenedorImagenesDinamicas, false);
        ImageView imgMiniatura = vistaItem.findViewById(R.id.imgMiniatura);
        Glide.with(this).load(urlImagen).placeholder(R.drawable.ic_launcher_foreground).into(imgMiniatura);
        vistaItem.findViewById(R.id.btnEliminarImagen).setOnClickListener(v -> {
            contenedorImagenesDinamicas.removeView(vistaItem);
            listaUrlsImagenes.remove(urlImagen);
        });
        contenedorImagenesDinamicas.addView(vistaItem);
    }
}