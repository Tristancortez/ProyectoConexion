package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import basededatos.DatabaseConnection;
import model.ChatIndividual;
import model.Grupo;

public class PanelListaChats extends JPanel {

    private DefaultListModel<String> modeloLista;
    private JList<String> listaChats;
    private List<ChatListener> listeners;
    private DatabaseConnection dbConnection;
    private Map<String, String> chatIdMap;

    public interface ChatListener {

        void onChatSeleccionado(String nombreChat, String idChat);

        void onNuevoChatSolicitado();
    }

    public PanelListaChats() {
        this.listeners = new ArrayList<>();
        this.chatIdMap = new HashMap<>();
        this.dbConnection = new DatabaseConnection();

        setBackground(new Color(240, 242, 245));
        inicializarComponentes();
        cargarChatsDesdeBD();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setPreferredSize(new Dimension(300, 0));

        // Panel de búsqueda
        JPanel panelBusqueda = crearPanelBusqueda();
        add(panelBusqueda, BorderLayout.NORTH);

        // Lista de chats con renderer personalizado
        modeloLista = new DefaultListModel<>();
        listaChats = new JList<>(modeloLista);
        listaChats.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaChats.setFixedCellHeight(70);
        listaChats.setBackground(Color.WHITE);
        listaChats.setBorder(null);

        // Renderer personalizado para los chats
        listaChats.setCellRenderer(new ChatListRenderer());

        // Listener para selección de chat
        listaChats.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int index = listaChats.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        String chatSeleccionado = modeloLista.getElementAt(index);
                        String nombreChat = chatSeleccionado.split("\\|")[0];
                        notificarChatSeleccionado(nombreChat);
                    }
                }
            }
        });

        JScrollPane scrollLista = new JScrollPane(listaChats);
        scrollLista.setBorder(null);
        add(scrollLista, BorderLayout.CENTER);

        // Panel de nuevo chat flotante
        JPanel panelNuevoChat = crearPanelNuevoChat();
        add(panelNuevoChat, BorderLayout.SOUTH);
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 150, 136));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Chats");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JTextField campoBusqueda = new JTextField();
        campoBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 100)),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        campoBusqueda.setBackground(new Color(255, 255, 255, 30));
        campoBusqueda.setForeground(Color.WHITE);
        campoBusqueda.setCaretColor(Color.WHITE);
        campoBusqueda.setText("Buscar chats...");

        // Listener para limpiar texto cuando se hace clic
        campoBusqueda.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (campoBusqueda.getText().equals("Buscar chats...")) {
                    campoBusqueda.setText("");
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (campoBusqueda.getText().isEmpty()) {
                    campoBusqueda.setText("Buscar chats...");
                }
            }
        });

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(campoBusqueda, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelNuevoChat() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 15, 15, 15));
        panel.setBackground(new Color(240, 242, 245));

        JButton btnNuevoChat = new JButton("+ Nuevo Chat");
        btnNuevoChat.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNuevoChat.setBackground(new Color(0, 150, 136));
        btnNuevoChat.setForeground(Color.WHITE);
        btnNuevoChat.setBorder(new EmptyBorder(12, 20, 12, 20));
        btnNuevoChat.setFocusPainted(false);

        btnNuevoChat.addActionListener(e -> notificarNuevoChat());

        panel.add(btnNuevoChat, BorderLayout.CENTER);
        return panel;
    }

    private void cargarChatsDesdeBD() {
        modeloLista.clear();
        chatIdMap.clear();

        // Cargar TODOS los chats individuales
        List<ChatIndividual> chatsIndividuales = dbConnection.obtenerTodosLosChatsIndividuales();

        // Cargar TODOS los grupos
        List<Grupo> grupos = dbConnection.obtenerTodosLosGrupos();

        System.out.println("Chats individuales encontrados: " + chatsIndividuales.size());
        System.out.println("Grupos encontrados: " + grupos.size());

        if (chatsIndividuales.isEmpty() && grupos.isEmpty()) {
            System.out.println("No se encontraron chats ni grupos en la base de datos");
            agregarChatDesdeBD("No hay chats disponibles", "Use la base de datos para agregar chats", "", "NULL");
        } else {
            // Agregar chats individuales
            for (ChatIndividual chat : chatsIndividuales) {
                String ultimoMensaje = dbConnection.obtenerUltimoMensajeIndividual(chat.getIdChat());
                String hora = dbConnection.obtenerHoraUltimoMensajeIndividual(chat.getIdChat());
                agregarChatDesdeBD(chat.getNombreContacto(), ultimoMensaje, hora, chat.getIdChat());
            }

            // Agregar grupos
            for (Grupo grupo : grupos) {
                String ultimoMensaje = dbConnection.obtenerUltimoMensajeGrupal(grupo.getIdGrupo());
                String hora = dbConnection.obtenerHoraUltimoMensajeGrupal(grupo.getIdGrupo());
                // ⚠️ IMPORTANTE: El ID del chat para grupos debe empezar con "GRUPO_"
                agregarChatDesdeBD("👥 " + grupo.getNombreGrupo(), ultimoMensaje, hora, "GRUPO_" + grupo.getIdGrupo());
            }
        }
    }

    public void agregarChatDesdeBD(String nombreChat, String ultimoMensaje, String hora, String idChat) {
        modeloLista.addElement(nombreChat + "|" + ultimoMensaje + "|" + hora);
        chatIdMap.put(nombreChat, idChat);
    }

    public void agregarChat(String nombreChat) {
        agregarChat(nombreChat, "", "");
    }

    public void agregarChat(String nombreChat, String ultimoMensaje, String hora) {
        modeloLista.addElement(nombreChat + "|" + ultimoMensaje + "|" + hora);
    }

    public void eliminarChatSeleccionado() {
        int indiceSeleccionado = listaChats.getSelectedIndex();
        if (indiceSeleccionado >= 0) {
            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Estás seguro de eliminar este chat?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (respuesta == JOptionPane.YES_OPTION) {
                String elemento = modeloLista.getElementAt(indiceSeleccionado);
                String nombreChat = elemento.split("\\|")[0];
                chatIdMap.remove(nombreChat);
                modeloLista.remove(indiceSeleccionado);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un chat para eliminar",
                    "Sin selección",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public String getChatSeleccionado() {
        int indiceSeleccionado = listaChats.getSelectedIndex();
        if (indiceSeleccionado >= 0) {
            String elemento = modeloLista.getElementAt(indiceSeleccionado);
            return elemento.split("\\|")[0];
        }
        return null;
    }

    public void agregarChatListener(ChatListener listener) {
        listeners.add(listener);
    }

    public void removerChatListener(ChatListener listener) {
        listeners.remove(listener);
    }

    private void notificarChatSeleccionado(String nombreChat) {
        String idChat = chatIdMap.get(nombreChat);
        for (ChatListener listener : listeners) {
            listener.onChatSeleccionado(nombreChat, idChat);
        }
    }

    private void notificarNuevoChat() {
        for (ChatListener listener : listeners) {
            listener.onNuevoChatSolicitado();
        }
    }

    /**
     * Método para actualizar la lista de chats (útil para refrescar después de
     * cambios)
     */
    public void actualizarListaChats() {
        cargarChatsDesdeBD();
    }

    public void cerrarConexion() {
        if (dbConnection != null) {
            dbConnection.cerrarConexion();
        }
    }

    // Renderer personalizado para la lista de chats
    private class ChatListRenderer extends JPanel implements ListCellRenderer<String> {

        private JLabel labelNombre;
        private JLabel labelMensaje;
        private JLabel labelHora;
        private JLabel labelIcono;

        public ChatListRenderer() {
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setOpaque(true);

            JPanel panelTexto = new JPanel(new BorderLayout());
            panelTexto.setOpaque(false);

            labelNombre = new JLabel();
            labelNombre.setFont(new Font("Segoe UI", Font.BOLD, 14));
            labelNombre.setForeground(Color.BLACK);

            labelMensaje = new JLabel();
            labelMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            labelMensaje.setForeground(new Color(100, 100, 100));

            labelHora = new JLabel();
            labelHora.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            labelHora.setForeground(new Color(150, 150, 150));
            labelHora.setHorizontalAlignment(JLabel.RIGHT);

            JPanel panelSuperior = new JPanel(new BorderLayout());
            panelSuperior.setOpaque(false);
            panelSuperior.add(labelNombre, BorderLayout.CENTER);
            panelSuperior.add(labelHora, BorderLayout.EAST);

            panelTexto.add(panelSuperior, BorderLayout.NORTH);
            panelTexto.add(labelMensaje, BorderLayout.CENTER);

            labelIcono = new JLabel();
            labelIcono.setPreferredSize(new Dimension(50, 50));
            labelIcono.setHorizontalAlignment(JLabel.CENTER);
            labelIcono.setFont(new Font("Segoe UI", Font.BOLD, 16));
            labelIcono.setOpaque(true);
            labelIcono.setBackground(new Color(0, 150, 136));
            labelIcono.setForeground(Color.WHITE);
            labelIcono.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

            add(labelIcono, BorderLayout.WEST);
            add(panelTexto, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list,
                String value, int index, boolean isSelected, boolean cellHasFocus) {

            String[] partes = value.split("\\|");
            String nombre = partes[0];
            String mensaje = partes.length > 1 ? partes[1] : "";
            String hora = partes.length > 2 ? partes[2] : "";

            labelNombre.setText(nombre);
            labelMensaje.setText(mensaje.length() > 30 ? mensaje.substring(0, 30) + "..." : mensaje);
            labelHora.setText(hora);

            // Determinar icono basado en el tipo de chat
            if (nombre.startsWith("👥")) {
                // Es un grupo
                labelIcono.setText("👥");
                labelIcono.setBackground(new Color(156, 39, 176)); // Color púrpura para grupos
            } else if (nombre.equals("No hay chats disponibles")) {
                labelIcono.setText("💬");
                labelIcono.setBackground(new Color(150, 150, 150));
            } else {
                // Es un chat individual - usar primera letra del nombre
                labelIcono.setText(String.valueOf(nombre.charAt(0)).toUpperCase());
                labelIcono.setBackground(getColorForName(nombre));
            }

            if (isSelected) {
                setBackground(new Color(220, 240, 255));
                setBorder(new MatteBorder(0, 3, 0, 0, new Color(0, 150, 136)));
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : new Color(250, 250, 250));
                setBorder(new EmptyBorder(10, 15, 10, 15));
            }

            return this;
        }

        private Color getColorForName(String name) {
            if (name.equals("No hay chats disponibles")) {
                return new Color(150, 150, 150);
            }
            int hash = name.hashCode();
            Color[] colors = {
                new Color(0, 150, 136), // Verde azulado
                new Color(156, 39, 176), // Púrpura
                new Color(255, 87, 34), // Naranja
                new Color(63, 81, 181), // Azul
                new Color(233, 30, 99), // Rosa
                new Color(76, 175, 80) // Verde
            };
            return colors[Math.abs(hash) % colors.length];
        }
    }
}
