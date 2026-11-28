package com.ispc.florappmovil.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Categoria implements Serializable {
    @SerializedName("id")
    private Integer id;
    @SerializedName("categoria")
    private String categoria;

    @SerializedName("descripcion")
    private String descripcion;

    public Categoria() {
    }

    public Categoria(Integer id, String categoria, String descripcion) {
        this.id = id;
        this.categoria = categoria;
        this.descripcion = descripcion;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
    public String getCategoria() {
        return categoria;
    }
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public  String toString() {
        return categoria != null ? categoria: "";
    }
}
