package controlador;

import dao.PersonaDAO;
import modelo.Persona;
import util.ConexionDB;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR - PersonaControlador
 * Intermediario entre Vista y Modelo/DAO.
 * Contiene la lógica de negocio y validaciones.
 * Arquitectura MVC - Capa Controlador
 */
public class PersonaControlador {

    private final PersonaDAO dao;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PersonaControlador() {
        this.dao = new PersonaDAO();
    }

    // ── CRUD ───────────────────────────────────────────────

    /**
     * Registra una nueva persona tras validar los campos.
     * @return null si éxito; mensaje de error si falla.
     */
    public String registrar(String nombre, String apellido1, String apellido2,
                            String cedula, String fechaNacStr, String genero,
                            String email, String telefono, String direccion,
                            String ciudad, String departamento) {
        // Validaciones
        String error = validarCampos(nombre, apellido1, cedula, fechaNacStr, email);
        if (error != null) return error;

        // Verificar cédula única
        try {
            if (dao.buscarPorCedula(cedula) != null)
                return "La cédula " + cedula + " ya está registrada.";

            LocalDate fechaNac = LocalDate.parse(fechaNacStr, FMT);
            Persona p = new Persona(nombre.trim(), apellido1.trim(),
                    apellido2 == null ? "" : apellido2.trim(),
                    cedula.trim(), fechaNac, genero, email.trim(),
                    telefono, direccion, ciudad, departamento);
            dao.insertar(p);
            return null; // éxito

        } catch (SQLException e) {
            return "Error de base de datos: " + e.getMessage();
        }
    }

    /**
     * Actualiza los datos de una persona existente.
     */
    public String actualizar(int idPersona, String nombre, String apellido1,
                             String apellido2, String cedula, String fechaNacStr,
                             String genero, String email, String telefono,
                             String direccion, String ciudad, String departamento) {
        String error = validarCampos(nombre, apellido1, cedula, fechaNacStr, email);
        if (error != null) return error;

        try {
            LocalDate fechaNac = LocalDate.parse(fechaNacStr, FMT);
            Persona p = new Persona(nombre.trim(), apellido1.trim(),
                    apellido2 == null ? "" : apellido2.trim(),
                    cedula.trim(), fechaNac, genero, email.trim(),
                    telefono, direccion, ciudad, departamento);
            p.setIdPersona(idPersona);
            dao.actualizar(p);
            return null;
        } catch (SQLException e) {
            return "Error al actualizar: " + e.getMessage();
        }
    }

    /**
     * Elimina lógicamente (desactiva) una persona.
     */
    public String eliminar(int idPersona) {
        try {
            dao.eliminar(idPersona);
            return null;
        } catch (SQLException e) {
            return "Error al eliminar: " + e.getMessage();
        }
    }

    // ── Consultas ──────────────────────────────────────────

    public List<Persona> listarTodos() {
        try { return dao.listarTodos(); }
        catch (SQLException e) {
            System.err.println("Error listando personas: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Persona buscarPorId(int id) {
        try { return dao.buscarPorId(id); }
        catch (SQLException e) { return null; }
    }

    public List<Persona> buscar(String termino) {
        if (termino == null || termino.isBlank()) return listarTodos();
        try { return dao.buscar(termino); }
        catch (SQLException e) { return new ArrayList<>(); }
    }

    public List<Object[]> obtenerReporte() {
        try { return dao.obtenerReporte(); }
        catch (SQLException e) {
            System.err.println("Error obteniendo reporte: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── Validaciones ───────────────────────────────────────

    private String validarCampos(String nombre, String apellido1,
                                  String cedula, String fechaStr, String email) {
        if (esVacio(nombre))    return "El nombre es obligatorio.";
        if (esVacio(apellido1)) return "El primer apellido es obligatorio.";
        if (esVacio(cedula))    return "La cédula es obligatoria.";
        if (!cedula.matches("\\d{6,15}"))
            return "La cédula debe contener entre 6 y 15 dígitos.";
        if (esVacio(fechaStr))  return "La fecha de nacimiento es obligatoria.";

        try {
            LocalDate fn = LocalDate.parse(fechaStr, FMT);
            if (fn.isAfter(LocalDate.now()))
                return "La fecha de nacimiento no puede ser futura.";
            if (fn.isBefore(LocalDate.of(1900, 1, 1)))
                return "La fecha de nacimiento no es válida.";
        } catch (DateTimeParseException e) {
            return "Formato de fecha inválido. Use dd/MM/yyyy.";
        }

        if (!esVacio(email) && !email.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$"))
            return "El correo electrónico no tiene formato válido.";

        return null; // todo OK
    }

    private boolean esVacio(String s) {
        return s == null || s.isBlank();
    }

    // ── Conexión ───────────────────────────────────────────
    public boolean verificarConexion() {
        return ConexionDB.isConectado();
    }

    public void cerrarConexion() {
        ConexionDB.cerrarConexion();
    }
}
