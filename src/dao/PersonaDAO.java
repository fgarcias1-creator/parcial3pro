package dao;

import modelo.Persona;
import util.ConexionDB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO - Acceso a datos de Persona
 * Implementa todas las operaciones CRUD + reportes.
 * Arquitectura MVC - Capa DAO (parte del Modelo)
 */
public class PersonaDAO {

    // ── SQL ────────────────────────────────────────────────
    private static final String INSERT =
        "INSERT INTO personas (nombre, apellido1, apellido2, cedula, fecha_nac, " +
        "genero, email, telefono, direccion, ciudad, departamento) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE =
        "UPDATE personas SET nombre=?, apellido1=?, apellido2=?, cedula=?, " +
        "fecha_nac=?, genero=?, email=?, telefono=?, direccion=?, " +
        "ciudad=?, departamento=?, fecha_mod=SYSTIMESTAMP WHERE id_persona=?";

    private static final String DELETE_LOGICO =
        "UPDATE personas SET activo='N', fecha_mod=SYSTIMESTAMP WHERE id_persona=?";

    private static final String SELECT_ID =
        "SELECT * FROM personas WHERE id_persona=?";

    private static final String SELECT_CEDULA =
        "SELECT * FROM personas WHERE cedula=? AND activo='S'";

    private static final String SELECT_TODOS =
        "SELECT * FROM vw_reporte_personas";

    private static final String SELECT_BUSCAR =
        "SELECT * FROM personas WHERE activo='S' AND " +
        "(UPPER(nombre) LIKE UPPER(?) OR UPPER(apellido1) LIKE UPPER(?) " +
        "OR cedula LIKE ?)";

    // ── Insertar ───────────────────────────────────────────
    public boolean insertar(Persona p) throws SQLException {
        Connection con = ConexionDB.getConexion();
        try (PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido1());
            ps.setString(3, p.getApellido2());
            ps.setString(4, p.getCedula());
            ps.setDate  (5, Date.valueOf(p.getFechaNac()));
            ps.setString(6, p.getGenero());
            ps.setString(7, p.getEmail());
            ps.setString(8, p.getTelefono());
            ps.setString(9, p.getDireccion());
            ps.setString(10, p.getCiudad());
            ps.setString(11, p.getDepartamento());
            int filas = ps.executeUpdate();
            ConexionDB.commit();
            return filas > 0;
        } catch (SQLException e) {
            ConexionDB.rollback();
            throw e;
        }
    }

    // ── Actualizar ─────────────────────────────────────────
    public boolean actualizar(Persona p) throws SQLException {
        Connection con = ConexionDB.getConexion();
        try (PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1,  p.getNombre());
            ps.setString(2,  p.getApellido1());
            ps.setString(3,  p.getApellido2());
            ps.setString(4,  p.getCedula());
            ps.setDate  (5,  Date.valueOf(p.getFechaNac()));
            ps.setString(6,  p.getGenero());
            ps.setString(7,  p.getEmail());
            ps.setString(8,  p.getTelefono());
            ps.setString(9,  p.getDireccion());
            ps.setString(10, p.getCiudad());
            ps.setString(11, p.getDepartamento());
            ps.setInt   (12, p.getIdPersona());
            int filas = ps.executeUpdate();
            ConexionDB.commit();
            return filas > 0;
        } catch (SQLException e) {
            ConexionDB.rollback();
            throw e;
        }
    }

    // ── Eliminar lógico ────────────────────────────────────
    public boolean eliminar(int idPersona) throws SQLException {
        Connection con = ConexionDB.getConexion();
        try (PreparedStatement ps = con.prepareStatement(DELETE_LOGICO)) {
            ps.setInt(1, idPersona);
            int filas = ps.executeUpdate();
            ConexionDB.commit();
            return filas > 0;
        } catch (SQLException e) {
            ConexionDB.rollback();
            throw e;
        }
    }

    // ── Buscar por ID ──────────────────────────────────────
    public Persona buscarPorId(int id) throws SQLException {
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(SELECT_ID)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── Buscar por cédula ──────────────────────────────────
    public Persona buscarPorCedula(String cedula) throws SQLException {
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(SELECT_CEDULA)) {
            ps.setString(1, cedula);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── Listar todos (desde VIEW) ──────────────────────────
    public List<Persona> listarTodos() throws SQLException {
        List<Persona> lista = new ArrayList<>();
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(SELECT_TODOS)) {
            while (rs.next()) lista.add(mapearVista(rs));
        }
        return lista;
    }

    // ── Búsqueda por nombre/cédula ─────────────────────────
    public List<Persona> buscar(String termino) throws SQLException {
        List<Persona> lista = new ArrayList<>();
        String like = "%" + termino + "%";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(SELECT_BUSCAR)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── Reporte desde VIEW ─────────────────────────────────
    public List<Object[]> obtenerReporte() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql = "SELECT nombre_completo, cedula, fecha_nacimiento, " +
                     "edad_actual, genero_desc, email, telefono, ciudad, " +
                     "departamento, estado, fecha_registro FROM vw_reporte_personas";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getString("nombre_completo"),
                    rs.getString("cedula"),
                    rs.getString("fecha_nacimiento"),
                    rs.getInt   ("edad_actual"),
                    rs.getString("genero_desc"),
                    rs.getString("email"),
                    rs.getString("telefono"),
                    rs.getString("ciudad"),
                    rs.getString("departamento"),
                    rs.getString("estado"),
                    rs.getString("fecha_registro")
                });
            }
        }
        return filas;
    }

    // ── Mapeo ResultSet → Persona (tabla) ──────────────────
    private Persona mapear(ResultSet rs) throws SQLException {
        Persona p = new Persona();
        p.setIdPersona  (rs.getInt   ("id_persona"));
        p.setNombre     (rs.getString("nombre"));
        p.setApellido1  (rs.getString("apellido1"));
        p.setApellido2  (rs.getString("apellido2"));
        p.setCedula     (rs.getString("cedula"));
        Date d = rs.getDate("fecha_nac");
        if (d != null) p.setFechaNac(d.toLocalDate());
        p.setEdad       (rs.getInt   ("edad"));
        p.setGenero     (rs.getString("genero"));
        p.setEmail      (rs.getString("email"));
        p.setTelefono   (rs.getString("telefono"));
        p.setDireccion  (rs.getString("direccion"));
        p.setCiudad     (rs.getString("ciudad"));
        p.setDepartamento(rs.getString("departamento"));
        p.setActivo     (rs.getString("activo"));
        p.setFechaReg   (rs.getTimestamp("fecha_reg"));
        return p;
    }

    // ── Mapeo ResultSet → Persona (VIEW) ───────────────────
    private Persona mapearVista(ResultSet rs) throws SQLException {
        Persona p = new Persona();
        p.setIdPersona  (rs.getInt   ("id_persona"));
        p.setNombre     (rs.getString("nombre"));
        p.setApellido1  (rs.getString("apellido1"));
        p.setApellido2  (rs.getString("apellido2"));
        p.setCedula     (rs.getString("cedula"));
        p.setEdad       (rs.getInt   ("edad_actual"));
        p.setEmail      (rs.getString("email"));
        p.setTelefono   (rs.getString("telefono"));
        p.setCiudad     (rs.getString("ciudad"));
        p.setDepartamento(rs.getString("departamento"));
        return p;
    }
}
