/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package basededatos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.ChatIndividual;
import model.Mensaje;
import model.Grupo;

public class DatabaseConnection {

    // CONFIGURACIÓN DE CONEXIÓN
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XE";
    private static final String USER = "SYSTEM";
    private static final String PASSWORD = "oracle";

    private Connection connection;
    private boolean conexionExitosa = false;

    public DatabaseConnection() {
        conectar();
    }

    private void conectar() {
        try {
            System.out.println("=== CONFIGURACIÓN ORACLE ===");
            System.out.println("URL: " + URL);
            System.out.println("Usuario: " + USER);
            System.out.println("Contraseña: " + PASSWORD.replaceAll(".", "*"));

            // 1. Cargar driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            System.out.println("✅ Driver JDBC cargado");

            // 2. Establecer conexión
            System.out.println("Conectando a Oracle...");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            conexionExitosa = true;

            // 3. Verificar conexión
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("🎉 ¡CONEXIÓN EXITOSA A ORACLE!");
            System.out.println("🎉 Base de datos: " + meta.getDatabaseProductName());
            System.out.println("🎉 Versión: " + meta.getDatabaseProductVersion());

        } catch (ClassNotFoundException e) {
            System.err.println("❌ ERROR: Driver Oracle JDBC no encontrado");
            mostrarErrorDriver();
        } catch (SQLException e) {
            System.err.println("❌ ERROR SQL: " + e.getMessage());
            System.err.println("❌ Código error: " + e.getErrorCode());
            mostrarErrorConexion(e);
        }
    }

    private void mostrarErrorDriver() {
        JOptionPane.showMessageDialog(null,
                "Driver Oracle JDBC no encontrado.\n\n"
                + "Solución:\n"
                + "1. Descarga ojdbc8.jar desde Oracle\n"
                + "2. En NetBeans: clic derecho en proyecto → Properties → Libraries\n"
                + "3. Add JAR/Folder → Selecciona ojdbc8.jar\n"
                + "4. Click OK y reinicia la aplicación\n\n"
                + "La aplicación funcionará en modo demo por ahora.",
                "Falta Driver JDBC",
                JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarErrorConexion(SQLException e) {
        String mensaje = "Error de conexión: " + e.getMessage() + "\n\n";

        if (e.getErrorCode() == 1017) {
            mensaje += "ERROR ORA-01017: Usuario o contraseña inválidos\n";
            mensaje += "Verifica las credenciales en DatabaseConnection.java";
        } else {
            mensaje += "Aunque SQL*Plus funciona, Java no puede conectar.\n";
            mensaje += "Probable causa: " + e.getMessage();
        }

        JOptionPane.showMessageDialog(null,
                mensaje,
                "Error de Conexión JDBC",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Obtiene TODOS los chats individuales sin filtrar por usuario
     */
    public List<ChatIndividual> obtenerTodosLosChatsIndividuales() {
        List<ChatIndividual> chats = new ArrayList<>();

        if (!conexionExitosa) {
            System.out.println("MODO DEMO: Cargando chats de ejemplo");
            chats.add(new ChatIndividual("CHAT000001", "Ana García López", "5533445566", null));
            chats.add(new ChatIndividual("CHAT000002", "Carlos Martínez", "5544778899", null));
            return chats;
        }

        String sql = """
            SELECT c.ID_CHATINDIVIDUAL, 
                   co.NOMBRE || ' ' || co.APELLIDO_PAT || ' ' || co.APELLIDO_MAT AS NOMBRE_COMPLETO,
                   co.NUM_TEL, 
                   co.FOTO_PERFIL,
                   c.FECHA_CREACION
            FROM CHATSINDIVIDUALES c
            JOIN CONTACTOS co ON c.NUM_TELEFONO = co.NUM_TEL
            ORDER BY c.FECHA_CREACION DESC
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ChatIndividual chat = new ChatIndividual(
                        rs.getString("ID_CHATINDIVIDUAL"),
                        rs.getString("NOMBRE_COMPLETO").trim(),
                        rs.getString("NUM_TEL"),
                        rs.getBlob("FOTO_PERFIL")
                );
                chats.add(chat);
            }
            System.out.println("✅ Todos los chats individuales cargados: " + chats.size());

        } catch (SQLException e) {
            System.err.println("❌ Error al cargar todos los chats: " + e.getMessage());
            e.printStackTrace();
        }
        return chats;
    }

    /**
     * Obtiene TODOS los grupos
     */
    public List<Grupo> obtenerTodosLosGrupos() {
        List<Grupo> grupos = new ArrayList<>();

        if (!conexionExitosa) {
            System.out.println("MODO DEMO: Cargando grupos de ejemplo");
            grupos.add(new Grupo("GRUPO001", "Amigos del Trabajo", "Compañeros de oficina", null));
            grupos.add(new Grupo("GRUPO002", "Familia", "Grupo familiar", null));
            return grupos;
        }

        String sql = """
            SELECT g.ID_GRUPO, g.NOMBRE_GRUPO, g.DESCRIPCION, p.IMAGEN_GRUPO
            FROM GRUPOS g
            LEFT JOIN PORTADAG p ON g.ID_GRUPO_IMAGEN = p.ID_GRUPO_IMAGEN
            ORDER BY g.FECHA_CREACION DESC
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Grupo grupo = new Grupo(
                        rs.getString("ID_GRUPO"),
                        rs.getString("NOMBRE_GRUPO"),
                        rs.getString("DESCRIPCION"),
                        rs.getBlob("IMAGEN_GRUPO")
                );
                grupos.add(grupo);
            }
            System.out.println("✅ Todos los grupos cargados: " + grupos.size());

        } catch (SQLException e) {
            System.err.println("❌ Error al cargar grupos: " + e.getMessage());
            e.printStackTrace();
        }
        return grupos;
    }

    /**
     * Obtiene el último mensaje de un chat individual
     */
    public String obtenerUltimoMensajeIndividual(String idChat) {
        if (!conexionExitosa || idChat == null || idChat.equals("NULL")) {
            return "Nuevo chat";
        }

        String sql = """
            SELECT CONTENIDO 
            FROM MENSAJESINDIVIDUALES 
            WHERE ID_CHATINDIVIDUAL = ? 
            ORDER BY FECHAHORA DESC 
            FETCH FIRST 1 ROW ONLY
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, idChat);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String mensaje = rs.getString("CONTENIDO");
                return mensaje.length() > 30 ? mensaje.substring(0, 30) + "..." : mensaje;
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener último mensaje individual: " + e.getMessage());
        }
        return "Nuevo chat";
    }

    /**
     * Obtiene la hora del último mensaje de un chat individual
     */
    public String obtenerHoraUltimoMensajeIndividual(String idChat) {
        if (!conexionExitosa || idChat == null || idChat.equals("NULL")) {
            return "Ahora";
        }

        String sql = """
            SELECT TO_CHAR(FECHAHORA, 'HH24:MI') as HORA
            FROM MENSAJESINDIVIDUALES 
            WHERE ID_CHATINDIVIDUAL = ? 
            ORDER BY FECHAHORA DESC 
            FETCH FIRST 1 ROW ONLY
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, idChat);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("HORA");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener hora del último mensaje individual: " + e.getMessage());
        }
        return "Ahora";
    }

    /**
     * Obtiene el último mensaje de un grupo
     */
    public String obtenerUltimoMensajeGrupal(String idGrupo) {
        if (!conexionExitosa || idGrupo == null) {
            return "Nuevo grupo";
        }

        String sql = """
            SELECT CONTENIDO_TEXTO 
            FROM MENSAJESGRUPALES 
            WHERE ID_GRUPO = ? 
            ORDER BY FECHA_HORA DESC 
            FETCH FIRST 1 ROW ONLY
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, idGrupo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String mensaje = rs.getString("CONTENIDO_TEXTO");
                return mensaje.length() > 30 ? mensaje.substring(0, 30) + "..." : mensaje;
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener último mensaje grupal: " + e.getMessage());
        }
        return "Nuevo grupo";
    }

    /**
     * Obtiene la hora del último mensaje de un grupo
     */
    public String obtenerHoraUltimoMensajeGrupal(String idGrupo) {
        if (!conexionExitosa || idGrupo == null) {
            return "Ahora";
        }

        String sql = """
            SELECT TO_CHAR(FECHA_HORA, 'HH24:MI') as HORA
            FROM MENSAJESGRUPALES 
            WHERE ID_GRUPO = ? 
            ORDER BY FECHA_HORA DESC 
            FETCH FIRST 1 ROW ONLY
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, idGrupo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("HORA");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener hora del último mensaje grupal: " + e.getMessage());
        }
        return "Ahora";
    }

    /**
     * Obtiene mensajes de un chat individual
     */
    public List<Mensaje> obtenerMensajesChat(String idChat) {
        List<Mensaje> mensajes = new ArrayList<>();

        if (!conexionExitosa) {
            System.out.println("MODO DEMO: Cargando mensajes de ejemplo para " + idChat);
            mensajes.add(new Mensaje("¡Hola! ¿Cómo estás?", "Ana García López",
                    new java.sql.Timestamp(System.currentTimeMillis() - 3600000), "ENTREGADO"));
            mensajes.add(new Mensaje("Hola Ana, estoy bien gracias. ¿Y tú?", "Tú",
                    new java.sql.Timestamp(System.currentTimeMillis() - 1800000), "ENTREGADO"));
            return mensajes;
        }

        String sql = """
            SELECT m.CONTENIDO, m.FECHAHORA, m.ESTADO, m.MULTIMEDIA,
                   c.NOMBRE, c.APELLIDO_PAT, c.APELLIDO_MAT
            FROM MENSAJESINDIVIDUALES m
            JOIN CHATSINDIVIDUALES ch ON m.ID_CHATINDIVIDUAL = ch.ID_CHATINDIVIDUAL
            JOIN CONTACTOS c ON ch.NUM_TELEFONO = c.NUM_TEL
            WHERE m.ID_CHATINDIVIDUAL = ?
            ORDER BY m.FECHAHORA
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, idChat);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String remitente = rs.getString("NOMBRE") + " "
                        + rs.getString("APELLIDO_PAT") + " "
                        + rs.getString("APELLIDO_MAT");

                Mensaje mensaje = new Mensaje(
                        rs.getString("CONTENIDO"),
                        remitente.trim(),
                        rs.getTimestamp("FECHAHORA"),
                        rs.getString("ESTADO")
                );
                mensajes.add(mensaje);
            }
            System.out.println("✅ Mensajes cargados desde BD: " + mensajes.size());
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar mensajes: " + e.getMessage());
        }
        return mensajes;
    }

    public List<Mensaje> obtenerMensajesGrupales(String idGrupo) {
    List<Mensaje> mensajes = new ArrayList<>();
    
    if (!conexionExitosa) {
        System.out.println("MODO DEMO: Cargando mensajes grupales de ejemplo para " + idGrupo);
        mensajes.add(new Mensaje("¡Hola a todos!", "Carlos López", 
            new java.sql.Timestamp(System.currentTimeMillis() - 3600000), "ENTREGADO"));
        mensajes.add(new Mensaje("¿Cómo están?", "Ana García", 
            new java.sql.Timestamp(System.currentTimeMillis() - 1800000), "ENTREGADO"));
        return mensajes;
    }
    
    String sql = """
        SELECT mg.CONTENIDO_TEXTO, mg.FECHA_HORA, mg.ESTADO,
               c.NOMBRE, c.APELLIDO_PAT, c.APELLIDO_MAT
        FROM MENSAJESGRUPALES mg
        JOIN CONTACTOS c ON mg.ID_REMITENTE = c.NUM_TEL
        WHERE mg.ID_GRUPO = ?
        ORDER BY mg.FECHA_HORA
        """;
        
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, idGrupo);
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            String remitente = rs.getString("NOMBRE") + " " + 
                             rs.getString("APELLIDO_PAT") + " " + 
                             rs.getString("APELLIDO_MAT");
            
            Mensaje mensaje = new Mensaje(
                rs.getString("CONTENIDO_TEXTO"),
                remitente.trim(),
                rs.getTimestamp("FECHA_HORA"),
                rs.getString("ESTADO")
            );
            mensajes.add(mensaje);
        }
        System.out.println("✅ Mensajes grupales cargados desde BD: " + mensajes.size());
    } catch (SQLException e) {
        System.err.println("❌ Error al cargar mensajes grupales: " + e.getMessage());
    }
    return mensajes;
}
    /**
     * Inserta un mensaje en un chat individual
     */
    public boolean insertarMensaje(String idChat, String contenido) {
        if (!conexionExitosa) {
            System.out.println("MODO DEMO: Mensaje simulado - " + contenido);
            return true;
        }

        String sql = """
            INSERT INTO MENSAJESINDIVIDUALES (ID_MENSAJEINDIVIDUAL, ID_CHATINDIVIDUAL, 
            CONTENIDO, FECHAHORA, ESTADO, MULTIMEDIA)
            VALUES (?, ?, ?, SYSDATE, 'ENTREGADO', NULL)
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Generar ID único más robusto
            String idMensaje = generarIdMensajeUnico();

            stmt.setString(1, idMensaje);
            stmt.setString(2, idChat);
            stmt.setString(3, contenido);

            int filas = stmt.executeUpdate();
            System.out.println("✅ Mensaje guardado en BD Oracle: " + contenido);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar mensaje: " + e.getMessage());

            // Si es error de duplicado, intentar con otro ID
            if (e.getErrorCode() == 1) {
                System.out.println("Reintentando con nuevo ID...");
                return reintentarInsercion(idChat, contenido);
            }
            return false;
        }
    }

    public boolean insertarMensajeGrupal(String idGrupo, String contenido) {
        if (!conexionExitosa) {
            System.out.println("MODO DEMO: Mensaje grupal simulado - " + contenido);
            return true;
        }

        String sql = """
        INSERT INTO MENSAJESGRUPALES (ID_MENSAJE_GRUPO, ID_GRUPO, ID_REMITENTE, 
        CONTENIDO_TEXTO, FECHA_HORA, TIPO, ESTADO)
        VALUES (?, ?, ?, ?, SYSDATE, 'TEXTO', 'ENTREGADO')
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Generar ID único para el mensaje grupal
            String idMensaje = generarIdMensajeGrupalUnico();

            // Usar un remitente por defecto (podrías cambiarlo por el usuario actual)
            String idRemitente = "5522334455"; // Carlos López como ejemplo

            stmt.setString(1, idMensaje);
            stmt.setString(2, idGrupo);
            stmt.setString(3, idRemitente);
            stmt.setString(4, contenido);

            int filas = stmt.executeUpdate();
            System.out.println("✅ Mensaje grupal guardado en BD Oracle: " + contenido);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al guardar mensaje grupal: " + e.getMessage());

            // Si es error de duplicado, intentar con otro ID
            if (e.getErrorCode() == 1) {
                System.out.println("🔄 Reintentando mensaje grupal con nuevo ID...");
                return insertarMensajeGrupalConReintento(idGrupo, contenido);
            }
            return false;
        }
    }

    private String generarIdMensajeGrupalUnico() {
        // Consultar el máximo ID existente y incrementar
        String sql = "SELECT NVL(MAX(TO_NUMBER(SUBSTR(ID_MENSAJE_GRUPO, 3))), 0) FROM MENSAJESGRUPALES";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                int maxId = rs.getInt(1);
                String nuevoId = "MG" + String.format("%02d", maxId + 1);
                System.out.println("🔑 ID grupal generado: " + nuevoId);
                return nuevoId;
            }
        } catch (SQLException e) {
            System.err.println("Error al generar ID grupal: " + e.getMessage());
        }

        // Fallback
        return "MG01";
    }

    /**
     * Reintento para mensajes grupales
     */
    private boolean insertarMensajeGrupalConReintento(String idGrupo, String contenido) {
        String sql = """
        INSERT INTO MENSAJESGRUPALES (ID_MENSAJE_GRUPO, ID_GRUPO, ID_REMITENTE, 
        CONTENIDO_TEXTO, FECHA_HORA, TIPO, ESTADO)
        VALUES (?, ?, ?, ?, SYSDATE, 'TEXTO', 'ENTREGADO')
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Generar nuevo ID
            String idMensaje = generarIdMensajeGrupalUnico();

            String idRemitente = "5522334455"; // Carlos López como ejemplo

            stmt.setString(1, idMensaje);
            stmt.setString(2, idGrupo);
            stmt.setString(3, idRemitente);
            stmt.setString(4, contenido);

            int filas = stmt.executeUpdate();
            System.out.println("✅ Mensaje grupal guardado (reintento): " + contenido);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error en reintento grupal: " + e.getMessage());
            return false;
        }
    }

    private String generarIdMensajeUnico() {
        String sql = "SELECT NVL(MAX(TO_NUMBER(SUBSTR(ID_MENSAJEINDIVIDUAL, 4))), 0) FROM MENSAJESINDIVIDUALES";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                int maxId = rs.getInt(1);
                String nuevoId = "MSG" + String.format("%05d", maxId + 1);
                System.out.println("🔑 ID secuencial generado: " + nuevoId);
                return nuevoId;
            }
        } catch (SQLException e) {
            System.err.println("Error al generar ID secuencial: " + e.getMessage());
        }

        // Fallback
        return "MSG00001";
    }

    private boolean reintentarInsercion(String idChat, String contenido) {
        String sql = """
            INSERT INTO MENSAJESINDIVIDUALES (ID_MENSAJEINDIVIDUAL, ID_CHATINDIVIDUAL, 
            CONTENIDO, FECHAHORA, ESTADO, MULTIMEDIA)
            VALUES (?, ?, ?, SYSDATE, 'ENTREGADO', NULL)
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            // Segundo intento con ID diferente
            String idMensaje = generarIdMensajeUnico();

            stmt.setString(1, idMensaje);
            stmt.setString(2, idChat);
            stmt.setString(3, contenido);

            int filas = stmt.executeUpdate();
            System.out.println("✅ Mensaje guardado en BD Oracle (reintento): " + contenido);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error en reintento: " + e.getMessage());
            return false;
        }
    }

    /**
     * Método original para compatibilidad (puede ser eliminado si no se usa)
     */
    public List<ChatIndividual> obtenerChatsIndividuales(String idUsuario) {
        // Por compatibilidad, llamamos al método que obtiene todos los chats
        System.out.println("⚠️  Método obsoleto - usando obtenerTodosLosChatsIndividuales()");
        return obtenerTodosLosChatsIndividuales();
    }

    /**
     * Verifica si la conexión es exitosa
     */
    public boolean isConexionExitosa() {
        return conexionExitosa;
    }

    /**
     * Obtiene la conexión (solo para uso interno o casos especiales)
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Cierra la conexión a la base de datos
     */
    public void cerrarConexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Conexión Oracle cerrada");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cerrar conexión: " + e.getMessage());
        }
    }
}
