/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

/**
 *
 * @author Enrique A. Estrada
 */
import gui.VentanaPrincipal;
import javax.swing.*;

public class src {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        configurarLookAndFeelSimple();

        System.out.println("Iniciando aplicación de Chat...");
        System.out.println("Conectando a base de datos Oracle...");

        // Crear y mostrar la ventana principal
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    VentanaPrincipal ventana = new VentanaPrincipal();
                    ventana.setVisible(true);
                    System.out.println("Aplicación iniciada correctamente");
                } catch (Exception e) {
                    System.err.println("Error al iniciar la aplicación:");
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Error al iniciar la aplicación: " + e.getMessage(),
                            "Error Crítico",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    /**
     * Configuración simple y segura del Look and Feel
     */
    private static void configurarLookAndFeelSimple() {
        try {
            // Solo usar el Look and Feel del sistema, sin fallbacks complejos
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, usar el por defecto de Java sin intentar nada más
            System.out.println("Usando Look and Feel por defecto de Java");
        }
    }
}

