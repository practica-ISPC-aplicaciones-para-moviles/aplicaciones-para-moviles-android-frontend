package com.ispc.florappmovil.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Especie implements Serializable {
    @SerializedName("id")
    private Integer id;

    @SerializedName("nombre_comun")
    private String nombreComun;

    @SerializedName("nombre_cientifico")
    private String nombreCientifico;

    @SerializedName("descripcion")
    private String descripcion;

    @SerializedName("categoria")
    private Integer categoria; //ID de la categoria asociada

    @SerializedName("categoria_detalle")
    private Categoria categoriaDetalle; //Serializer anidado de solo lectura

    @SerializedName("usuario")
    private Integer usuario; //ID del usuario docente o admin creador

    @SerializedName("imagenes")
    private List<ImagenEspecie> imagenes; // Django devuelve las imágenes anidadas en el serializer de Especie

    public Especie() {
    }

    public Especie(String nombreComun, String nombreCientifico, String descripcion, Integer categoria, Integer usuario, List<ImagenEspecie> imagenes){
       this.nombreComun = nombreComun;
       this.nombreCientifico = nombreCientifico;
       this.descripcion = descripcion;
       this.categoria = categoria;
       this.usuario = usuario;
       this.imagenes = imagenes;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getNombreComun() {
        return nombreComun;
    }
    public void setNombreComun(String nombreComun) {
        this.nombreComun = nombreComun;
    }
    public String getNombreCientifico() {
        return nombreCientifico;
    }
    public void setNombreCientifico(String nombreCientifico) {
        this.nombreCientifico = nombreCientifico;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public Integer getCategoria() {
        return categoria;
    }
    public void setCategoria(Integer categoria) {
        this.categoria = categoria;
    }

    public Categoria getCategoriaDetalle() {
        return categoriaDetalle;
    }

    public void setCategoriaDetalle(Categoria categoriaDetalle) {
        this.categoriaDetalle = categoriaDetalle;
    }

    public Integer getUsuario() {
        return usuario;
    }

    public void setUsuario(Integer usuario) {
        this.usuario = usuario;
    }
    public List<ImagenEspecie> getImagenes() {
        return imagenes;
    }
    public void setImagenes(List<ImagenEspecie> imagenes) {
        this.imagenes = imagenes;
    }
}