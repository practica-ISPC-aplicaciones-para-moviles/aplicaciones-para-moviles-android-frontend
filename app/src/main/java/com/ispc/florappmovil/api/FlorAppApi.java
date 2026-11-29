package com.ispc.florappmovil.api;

import com.ispc.florappmovil.models.Categoria;
import com.ispc.florappmovil.models.ContactoRequest;
import com.ispc.florappmovil.models.Especie;
import com.ispc.florappmovil.models.LoginRequest;
import com.ispc.florappmovil.models.TokenResponse;
import com.ispc.florappmovil.models.Usuario;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface FlorAppApi {

    // === AUTENTICACION (Publicos) ===
    @POST("api/token/")
    Call<TokenResponse> loginUsuario(@Body LoginRequest loginRequest);

    // === USUARIOS ===
    @POST("api/usuarios/")
    Call<Usuario> registrarUsuario(@Body Usuario usuario);
    @GET("api/usuarios/")
    Call<List<Usuario>> obtenerUsuario(@Header("Authorization") String token);
    @GET("api/usuarios/{id}/")
    Call<Usuario> obtenerUsuario(@Header("Authorization") String token, @Path("id") int id);

    // Listado completo de usuarios para el Administrador (GET api/usuarios/)
    @GET("api/usuarios/")
    Call<List<Usuario>> obtenerUsuarios(@Header("Authorization") String token);

    // Perfil: actualizar los datos del usuario logueado
    @PUT("api/usuarios/{id}/")
    Call<Usuario> actualizarUsuario(@Header("Authorization") String token,
                                    @Path("id") int id,
                                    @Body Usuario usuario);
    @DELETE("api/usuarios/{id}/")
    Call<Void> eliminarUsuario(@Header("Authorization") String token, @Path("id") int id);

    // === ROLES ===
    @GET("api/roles/")
    Call<List<Map<String, Object>>> obtenerRoles(@Header("Authorization") String token);

    // === CATEGORIAS (Exploracion publica / gestion protegida) ===
    @GET("api/flora/categorias/")
    Call<List<Categoria>> obtenerCategorias();
    @POST("api/flora/categorias/")
    Call<Categoria> crearCategoria(@Header("Authorization") String token, @Body Categoria categoria);

    // === ESPECIES /FLORA ===
    @GET("api/flora/especies/")
    Call<List<Especie>> obtenerEspecies();

    @GET("api/flora/especies/{id}/")
    Call<Especie> obtenerEspecieDetalle(@Path("id") int id);

    @GET("api/flora/especies/mis-especies/")
    Call<List<Especie>> obtenerMisEspecies(@Header("Authorization") String token, @Body Especie especie);

    @POST("api/flora/especies/")
    Call<Especie> crearEspecie(@Header("Authorization") String token, @Body Especie especie);

    @PUT("api/flora/especies/{id}/")
    Call<Especie> actualizarEspecie(@Header("Authorization") String token,
                                    @Path("id") int id,
                                    @Body Especie especie);
    @DELETE("api/flora/especies/{id}/")
    Call<Void> eliminarEspecie(@Header("Authorization") String token, @Path("id") int id);

    // === CONTACTO (Publico) ===
    @POST("api/interacciones/")
    Call<Void> enviarContacto(@Body ContactoRequest contacto);
}
