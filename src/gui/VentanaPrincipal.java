/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import javax.swing.*;
import java.awt.*;
/**
 *
 * @author Enrique A. Estrada
 */
public class VentanaPrincipal extends JFrame{
      private final String currentUserNumTel = "5533445566"; // <-- estamos usando el de ana garcia
    private PanelListaChats panelListaChats;
    private PanelConversacion panelConversacion;
    
    public VentanaPrincipal() {
        setTitle("Chat App - Conectado a BD Oracle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());
        
        inicializarComponentes();
        configurarEventos();
        agregarWindowListener();
    }
    
    private void inicializarComponentes() {
      
        
        // Crear el panel dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setOneTouchExpandable(true);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        
        // Crear los paneles
        panelListaChats = new PanelListaChats();
        panelConversacion = new PanelConversacion(currentUserNumTel);
        
        splitPane.setLeftComponent(panelListaChats);
        splitPane.setRightComponent(panelConversacion);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private Image createAppIcon() {
        // Crear un icono simple para la app
        int size = 32;
        java.awt.Image image = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = (Graphics2D) image.getGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(0, 150, 136));
        g2d.fillRoundRect(0, 0, size, size, 8, 8);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("💬", 8, 22);
        g2d.dispose();
        return image;
    }
    
    private void configurarEventos() {
        panelListaChats.agregarChatListener(new PanelListaChats.ChatListener() {
            @Override
            public void onChatSeleccionado(String nombreChat, String idChat) {
                panelConversacion.setChatActual(nombreChat, idChat);
            }
            
            @Override
            public void onNuevoChatSolicitado() {
                JOptionPane.showMessageDialog(VentanaPrincipal.this,
                    "La creación de nuevos chats está deshabilitada.\nUse la base de datos para gestionar contactos.",
                    "Función no disponible",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
    
    private void agregarWindowListener() {
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                // Cerrar conexiones a la base de datos
                if (panelListaChats != null) {
                    panelListaChats.cerrarConexion();
                }
                if (panelConversacion != null) {
                    panelConversacion.cerrarConexion();
                }
            }
        });
    }
}