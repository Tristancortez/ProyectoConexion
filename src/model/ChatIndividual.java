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
public class ChatIndividual {
    private String idChat;
    private String nombreContacto;
    private String numeroTelefono;
    private Blob fotoPerfil;
    
    public ChatIndividual(String idChat, String nombreContacto, String numeroTelefono, Blob fotoPerfil) {
        this.idChat = idChat;
        this.nombreContacto = nombreContacto;
        this.numeroTelefono = numeroTelefono;
        this.fotoPerfil = fotoPerfil;
    }
    
    // Getters
    public String getIdChat() { return idChat; }
    public String getNombreContacto() { return nombreContacto; }
    public String getNumeroTelefono() { return numeroTelefono; }
    public Blob getFotoPerfil() { return fotoPerfil; }
    
    @Override
    public String toString() {
        return nombreContacto;
    }
}
