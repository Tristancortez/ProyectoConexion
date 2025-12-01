/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;
/**
 *
 * @author Enrique A. Estrada
 */
public class Mensaje {
    private String contenido;
    private String remitente;
    private Timestamp fechaHora;
    private String estado;
    
    public Mensaje(String contenido, String remitente, Timestamp fechaHora, String estado) {
        this.contenido = contenido;
        this.remitente = remitente;
        this.fechaHora = fechaHora;
        this.estado = estado;
    }
    
    // Getters
    public String getContenido() { return contenido; }
    public String getRemitente() { return remitente; }
    public Timestamp getFechaHora() { return fechaHora; }
    public String getEstado() { return estado; }
}
