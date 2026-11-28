package com.ispc.florappmovil.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ImagenEspecie implements Serializable {
    @SerializedName("id")
    private Integer id;

    @SerializedName("url")
    private String url;

    @SerializedName("fecha_subida")
    private String fechaSubida;

    public ImagenEspecie() {
    }
    public ImagenEspecie(String url) {
        this.url = url;
    }

    public ImagenEspecie(Integer id, String url, String fechaSubida) {
        this.id = id;
        this.url = url;
        this.fechaSubida = fechaSubida;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public String getFechaSubida() {
        return fechaSubida;
    }
    public void setFechaSubida(String fechaSubida) {
        this.fechaSubida = fechaSubida;
    }
}
