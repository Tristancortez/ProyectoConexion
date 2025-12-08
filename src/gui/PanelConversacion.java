/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import basededatos.DatabaseConnection;
import model.Mensaje;

public class PanelConversacion extends JPanel{
    private JTextArea areaMensajes;
    private JTextField campoEscritura;
    private JButton botonEnviar;
    private String chatActual;
    private String idChatActual;
    private JLabel labelContacto;
    private SimpleDateFormat dateFormat;
    private DatabaseConnection dbConnection;
//    private String usuarioActualNumTel = "5533445566"; // TEMPORAL
    private final String usuarioActualNumTel;
public PanelConversacion(String usuarioActualNumTel) {
    this.usuarioActualNumTel = usuarioActualNumTel;   // almacena el remitente actual

    setLayout(new BorderLayout());
    setBackground(new Color(240, 242, 245));
    dateFormat = new SimpleDateFormat("HH:mm");
    this.dbConnection = new DatabaseConnection();

    inicializarComponentes();
}

    
    private void inicializarComponentes() {
        JPanel panelSuperior = crearPanelSuperior();
        add(panelSuperior, BorderLayout.NORTH);
        
        JPanel panelMensajes = crearPanelMensajes();
        add(panelMensajes, BorderLayout.CENTER);
        
        JPanel panelInferior = crearPanelInferior();
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 150, 136));
        panel.setBorder(new EmptyBorder(10, 15, 10, 15));
        panel.setPreferredSize(new Dimension(0, 60));
        
        labelContacto = new JLabel("Selecciona un chat");
        labelContacto.setFont(new Font("Segoe UI", Font.BOLD, 16));
        labelContacto.setForeground(Color.WHITE);
        
        JLabel labelEstado = new JLabel("En línea");
        labelEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelEstado.setForeground(new Color(220, 220, 220));
        
        JPanel panelInfo = new JPanel(new BorderLayout());
        panelInfo.setBackground(new Color(0, 150, 136));
        panelInfo.add(labelContacto, BorderLayout.NORTH);
        panelInfo.add(labelEstado, BorderLayout.SOUTH);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotones.setBackground(new Color(0, 150, 136));
        
        JButton btnLlamar = crearBotonIcono("📞", new Color(255, 255, 255, 150));
        JButton btnVideo = crearBotonIcono("📹", new Color(255, 255, 255, 150));
        JButton btnInfo = crearBotonIcono("ⓘ", new Color(255, 255, 255, 150));
        
        panelBotones.add(btnLlamar);
        panelBotones.add(btnVideo);
        panelBotones.add(btnInfo);
        
        panel.add(panelInfo, BorderLayout.WEST);
        panel.add(panelBotones, BorderLayout.EAST);
        
        return panel;
    }
    
    private JButton crearBotonIcono(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setBorder(new EmptyBorder(5, 10, 5, 10));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        return boton;
    }
    
    private JPanel crearPanelMensajes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        areaMensajes = new JTextArea();
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        areaMensajes.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        areaMensajes.setBackground(new Color(229, 221, 213));
        
        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollMensajes.getViewport().setBackground(new Color(229, 221, 213));
        
        panel.add(scrollMensajes, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
            new EmptyBorder(10, 15, 10, 15)
        ));
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnAdjuntar = crearBotonAccion("📎");
        JButton btnEmoji = crearBotonAccion("😊");
        
        panelBotones.add(btnAdjuntar);
        panelBotones.add(btnEmoji);
        
        campoEscritura = new JTextField();
        campoEscritura.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoEscritura.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        botonEnviar = new JButton("Enviar");
        botonEnviar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        botonEnviar.setBackground(new Color(0, 150, 136));
        botonEnviar.setForeground(Color.WHITE);
        botonEnviar.setBorder(new EmptyBorder(10, 20, 10, 20));
        botonEnviar.setFocusPainted(false);
        
        ActionListener enviarAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                enviarMensaje();
            }
        };
        
        botonEnviar.addActionListener(enviarAction);
        campoEscritura.addActionListener(enviarAction);
        
        panel.add(panelBotones, BorderLayout.WEST);
        panel.add(campoEscritura, BorderLayout.CENTER);
        panel.add(botonEnviar, BorderLayout.EAST);
        
        return panel;
    }
    
    private JButton crearBotonAccion(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        boton.setBackground(Color.WHITE);
        boton.setBorder(new EmptyBorder(5, 10, 5, 10));
        boton.setFocusPainted(false);
        return boton;
    }
    
    private void enviarMensaje() {
        String mensaje = campoEscritura.getText().trim();
        if (!mensaje.isEmpty() && idChatActual != null && !idChatActual.equals("NULL")) {
            boolean exito;
            
            // Verificar si es un grupo (idChatActual comienza con "GRUPO_")
            if (idChatActual.startsWith("GRUPO_")) {
                // Es un grupo: extraer el ID real del grupo (quitar "GRUPO_")
                String idGrupo = idChatActual.substring(6); // "GRUPO_".length() = 6
                exito = dbConnection.insertarMensajeGrupal(idGrupo, mensaje, usuarioActualNumTel);
            } else {
                // Es un chat individual
                exito = dbConnection.insertarMensaje(idChatActual, mensaje);
            }
            
            if (exito) {
                String timestamp = dateFormat.format(new Date());
                areaMensajes.append("[" + timestamp + "] Tú: " + mensaje + "\n");
                campoEscritura.setText("");
                campoEscritura.requestFocus();
                
                // Auto-respuesta simulada solo para chats individuales
                if (!idChatActual.startsWith("GRUPO_")) {
                    simularRespuesta(mensaje);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error al enviar el mensaje", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } else if (idChatActual == null || idChatActual.equals("NULL")) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un chat válido primero", 
                "Sin chat seleccionado", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void simularRespuesta(String mensaje) {
        Timer timer = new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] respuestas = {
                    "¡Interesante!",
                    "¿En serio?",
                    "Jajaja, buena esa",
                    "Tienes razón",
                    "No estoy seguro...",
                    "¿Podrías explicarme más?"
                };
                String respuesta = respuestas[(int)(Math.random() * respuestas.length)];
                String timestamp = dateFormat.format(new Date());
                areaMensajes.append("[" + timestamp + "] " + chatActual + ": " + respuesta + "\n");
                
                // Guardar la respuesta en la base de datos
                if (idChatActual.startsWith("GRUPO_")) {
                    String idGrupo = idChatActual.substring(6);
                    dbConnection.insertarMensajeGrupal(idGrupo, respuesta, usuarioActualNumTel);
                } else {
                    dbConnection.insertarMensaje(idChatActual, respuesta);
                }
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    public void agregarMensaje(String remitente, String mensaje) {
        String timestamp = dateFormat.format(new Date());
        areaMensajes.append("[" + timestamp + "] " + remitente + ": " + mensaje + "\n");
    }
    
    public void limpiarChat() {
        areaMensajes.setText("");
    }
    
    public void cargarMensajesDesdeBD(String idChat) {
        if (idChat == null || idChat.equals("NULL")) {
            areaMensajes.setText("Selecciona un chat válido para ver los mensajes.");
            return;
        }
        
        limpiarChat();
        List<Mensaje> mensajes;
        
        // Verificar si es un grupo
        if (idChat.startsWith("GRUPO_")) {
            String idGrupo = idChat.substring(6);
            mensajes = dbConnection.obtenerMensajesGrupales(idGrupo);
        } else {
            mensajes = dbConnection.obtenerMensajesChat(idChat);
        }
        
        if (mensajes.isEmpty()) {
            areaMensajes.append("No hay mensajes en este chat.\n");
            areaMensajes.append("¡Envía el primer mensaje!\n");
        } else {
            for (Mensaje mensaje : mensajes) {
                String timestamp = dateFormat.format(mensaje.getFechaHora());
                areaMensajes.append("[" + timestamp + "] " + 
                                  mensaje.getRemitente() + ": " + 
                                  mensaje.getContenido() + "\n");
            }
        }
    }
    
    public void setChatActual(String chatActual, String idChat) {
        this.chatActual = chatActual;
        this.idChatActual = idChat;
        limpiarChat();
        labelContacto.setText(chatActual);
        
        if (idChat != null) {
            cargarMensajesDesdeBD(idChat);
        } else {
            areaMensajes.append("Chat no válido o sin ID.\n");
        }
    }
    
    public String getChatActual() {
        return chatActual;
    }
    
    public void cerrarConexion() {
        if (dbConnection != null) {
            dbConnection.cerrarConexion();
        }
    }
}