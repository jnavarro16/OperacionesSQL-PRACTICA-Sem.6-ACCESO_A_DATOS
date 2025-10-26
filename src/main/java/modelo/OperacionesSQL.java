package modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class OperacionesSQL {
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    public static void main(String[] args) {
        // cargamos las propiedades de conexion
        loadDatabaseProperties();

        // Conectamos a la BBDD
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD))
        {
            // Metodo para mostrar todas las asignaturas
            obtenerAsignaturas(con);

            //1. Consulta de estudiantes por casa
            estudiantesPorCasa(con, "Gryffindor");

            //2. Obtener la mascota de un estudiante específico
            mascotaDeEstudiante(con, "Hermione", "Granger");

            //3. Número de estudiantes por casa
            numEstudiantesPorCasa(con);

            //4. Insertar una asignatura
            Asignatura accesoAsignatura = new Asignatura();
            accesoAsignatura.setNombre_asignatura("Programación Web");
            accesoAsignatura.setAula("2 DAM");
            accesoAsignatura.setObligatoria(true);

            int nuevaAsignaturaID = insertarAsignatura(con, accesoAsignatura);
            accesoAsignatura.setId_asignatura(nuevaAsignaturaID);

            //5. Modificar el aula de una asignatura
            modificarAulaAsignatura(con, nuevaAsignaturaID, "1 DAM");

            //6. Eliminar una asignatura
            eliminarAsignatura(con, nuevaAsignaturaID);

        } catch (SQLException ex) {
            System.err.println("Error al conectar a la base de datos: " + ex.getMessage());
        }
    }

    private static void loadDatabaseProperties() {
        Properties properties = new Properties();
        try (InputStream input = OperacionesSQL.class.getClassLoader().getResourceAsStream("db.properties")) {
            properties.load(input);
            URL = properties.getProperty("db.url");
            USER = properties.getProperty("db.user");
            PASSWORD = properties.getProperty("db.password");
        } catch (IOException ex) {
            System.err.println("Error al cargar el archivo de propiedades: " + ex.getMessage());
        }
    }

    public static void obtenerAsignaturas(Connection con)
    {
        try {
            String sql = "SELECT nombre_asignatura FROM asignatura";
            PreparedStatement prepare = con.prepareStatement(sql);

            ResultSet rs = prepare.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);
            while (rs.next())
            {
                System.out.println("Asignatura: "+rs.getString("nombre_asignatura"));
            }
            rs.close();
            prepare.close();
        } catch (SQLException ex)
        {
            System.err.println("Error al mostrar todas las asignaturas: " + ex.getMessage());
        }
    }

    public static void estudiantesPorCasa(Connection con, String nombreCasa)
    {
        try{
            String sql = "SELECT estudiante.nombre, estudiante.apellido FROM estudiante " +
                    "JOIN casa ON estudiante.id_casa = casa.id_casa WHERE casa.nombre_casa = ?";
            PreparedStatement prepare = con.prepareStatement(sql);
            prepare.setString(1, nombreCasa);

            ResultSet rs = prepare.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);
            while (rs.next())
            {
                System.out.println("Estudiantes de la Casa " +nombreCasa+": \n" + " - " +rs.getString("nombre")+" "+ rs.getString("apellido"));
            }
            rs.close();
            prepare.close();
        } catch (SQLException ex)
        {
            System.err.println("Error al buscar los estudiantes por cada casa: " + ex.getMessage());
        }
    }

    public static void mascotaDeEstudiante(Connection con, String nombre, String apellido)
    {
        try{
            String sql = "SELECT nombre_mascota FROM mascota WHERE id_estudiante = " +
                    "(SELECT id_estudiante FROM estudiante WHERE nombre = ? AND apellido = ?)";
            PreparedStatement prepare = con.prepareStatement(sql);
            prepare.setString(1, nombre);
            prepare.setString(2, apellido);

            ResultSet rs = prepare.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);

            while (rs.next())
            {
                System.out.println(rs.getString("nombre_mascota") + " es la mascota de: " +nombre);
            }
            rs.close();
            prepare.close();
        }catch (SQLException ex)
        {
            System.err.println("Error al obtener la mascota del estudiante " +nombre+ " : " + ex.getMessage());
        }
    }

    public static void numEstudiantesPorCasa(Connection con) {
        try {
            String sql = "SELECT nombre_casa, COUNT(*) AS Total " +
                    "FROM casa JOIN estudiante ON casa.id_Casa = estudiante.id_casa " +
                    "GROUP BY nombre_casa";
            PreparedStatement prepare = con.prepareStatement(sql);

            ResultSet rs = prepare.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);
            while (rs.next()) {
                System.out.println("Casa: " + rs.getString("nombre_casa") + ", Total Estudiantes: " + rs.getInt("Total"));
            }
            rs.close();
            prepare.close();
        } catch (SQLException ex) {
            System.err.println("Error al contar los estudiantes: " + ex.getMessage());
        }
    }

    public static int insertarAsignatura(Connection con, Asignatura a) {
        int idGenerado = -1; // almacena el ID de la nueva asignatura
        try {
            String sql = "INSERT INTO asignatura (nombre_asignatura, aula, obligatoria) VALUES (?, ?, ?)";
            PreparedStatement prepare = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            prepare.setString(1, a.getNombre_asignatura());
            prepare.setString(2, a.getAula());
            prepare.setBoolean(3, true);

            int filasAfectadas = prepare.executeUpdate();
            System.out.println("Filas afectadas al insertar: " + filasAfectadas);

            // obtenemos el ID
            ResultSet rs = prepare.getGeneratedKeys();
            if (rs.next()) {
                idGenerado = rs.getInt(1);
            }

            rs.close();
            prepare.close();
            System.out.println("Asignatura insertado con ID: " + idGenerado);

        } catch (SQLException ex) {
            System.err.println("Error al insertar la asignatura: " + ex.getMessage());
            return -1;
        }
        return idGenerado;
    }

    public static void modificarAulaAsignatura(Connection con, int idAsignatura, String nuevaAula) {
        try {
            String sql = "UPDATE asignatura SET aula = ? WHERE id_asignatura = ?";
            PreparedStatement prepare = con.prepareStatement(sql);
            prepare.setString(1, nuevaAula);
            prepare.setInt(2, idAsignatura);

            int filasAfectadas = prepare.executeUpdate();
            System.out.println("Filas afectadas al modificar: " + filasAfectadas);
            prepare.close();

        } catch (SQLException ex) {
            System.err.println("Error al modificar el aula: " + ex.getMessage());
        }
    }

    public static void eliminarAsignatura(Connection con, int idAsignatura) {
        try {
            String sql = "DELETE FROM asignatura WHERE id_asignatura = ?";
            PreparedStatement prepare = con.prepareStatement(sql);
            prepare.setInt(1, idAsignatura);

            int filasAfectadas = prepare.executeUpdate();
            System.out.println("Asignatura eliminada, filas afectadas: " +filasAfectadas);
            prepare.close();

        } catch (SQLException ex) {
            System.err.println("Error al borrar la asignatura: " + ex.getMessage());
        }
    }
}