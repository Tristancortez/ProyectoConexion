/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Blob;
/**
 *
 * @author Enrique A. Estrada
 */
public class Grupo {

    private String idGrupo;
    private String nombreGrupo;
    private String descripcion;
    private Blob imagenGrupo;

    public Grupo(String idGrupo, String nombreGrupo, String descripcion, Blob imagenGrupo) {
        this.idGrupo = idGrupo;
        this.nombreGrupo = nombreGrupo;
        this.descripcion = descripcion;
        this.imagenGrupo = imagenGrupo;
    }

    // Getters
    public String getIdGrupo() {
        return idGrupo;
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Blob getImagenGrupo() {
        return imagenGrupo;
    }

    @Override
    public String toString() {
        return nombreGrupo;
    }
}
