package modelo;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * MODELO - Clase Persona
 * Representa la entidad Persona de la base de datos.
 * Arquitectura MVC - Capa Modelo
 */
public class Persona {

    // ── Atributos ──────────────────────────────────────────
    private int    idPersona;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private String cedula;
    private LocalDate fechaNac;
    private int    edad;          // calculado por BD (virtual)
    private String genero;        // "M", "F", "O"
    private String email;
    private String telefono;
    private String direccion;
    private String ciudad;
    private String departamento;
    private String activo;        // "S" / "N"
    private Timestamp fechaReg;
    private Timestamp fechaMod;

    // ── Constructores ──────────────────────────────────────
    public Persona() {}

    /** Constructor completo para alta/edición */
    public Persona(String nombre, String apellido1, String apellido2,
                   String cedula, LocalDate fechaNac, String genero,
                   String email, String telefono, String direccion,
                   String ciudad, String departamento) {
        this.nombre       = nombre;
        this.apellido1    = apellido1;
        this.apellido2    = apellido2;
        this.cedula       = cedula;
        this.fechaNac     = fechaNac;
        this.genero       = genero;
        this.email        = email;
        this.telefono     = telefono;
        this.direccion    = direccion;
        this.ciudad       = ciudad;
        this.departamento = departamento;
        this.activo       = "S";
    }

    // ── Método utilitario ──────────────────────────────────
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder(nombre);
        if (apellido1 != null) sb.append(" ").append(apellido1);
        if (apellido2 != null && !apellido2.isBlank()) sb.append(" ").append(apellido2);
        return sb.toString();
    }

    public String getFechaNacFormateada() {
        if (fechaNac == null) return "";
        return fechaNac.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getGeneroDescripcion() {
        if (genero == null) return "";
        return switch (genero) {
            case "M" -> "Masculino";
            case "F" -> "Femenino";
            default  -> "Otro";
        };
    }

    // ── Getters y Setters ──────────────────────────────────
    public int    getIdPersona()    { return idPersona; }
    public void   setIdPersona(int idPersona)       { this.idPersona = idPersona; }

    public String getNombre()       { return nombre; }
    public void   setNombre(String nombre)          { this.nombre = nombre; }

    public String getApellido1()    { return apellido1; }
    public void   setApellido1(String apellido1)    { this.apellido1 = apellido1; }

    public String getApellido2()    { return apellido2; }
    public void   setApellido2(String apellido2)    { this.apellido2 = apellido2; }

    public String getCedula()       { return cedula; }
    public void   setCedula(String cedula)          { this.cedula = cedula; }

    public LocalDate getFechaNac()  { return fechaNac; }
    public void   setFechaNac(LocalDate fechaNac)   { this.fechaNac = fechaNac; }

    public int    getEdad()         { return edad; }
    public void   setEdad(int edad)                 { this.edad = edad; }

    public String getGenero()       { return genero; }
    public void   setGenero(String genero)          { this.genero = genero; }

    public String getEmail()        { return email; }
    public void   setEmail(String email)            { this.email = email; }

    public String getTelefono()     { return telefono; }
    public void   setTelefono(String telefono)      { this.telefono = telefono; }

    public String getDireccion()    { return direccion; }
    public void   setDireccion(String direccion)    { this.direccion = direccion; }

    public String getCiudad()       { return ciudad; }
    public void   setCiudad(String ciudad)          { this.ciudad = ciudad; }

    public String getDepartamento() { return departamento; }
    public void   setDepartamento(String dep)       { this.departamento = dep; }

    public String getActivo()       { return activo; }
    public void   setActivo(String activo)          { this.activo = activo; }

    public Timestamp getFechaReg()  { return fechaReg; }
    public void   setFechaReg(Timestamp fechaReg)   { this.fechaReg = fechaReg; }

    public Timestamp getFechaMod()  { return fechaMod; }
    public void   setFechaMod(Timestamp fechaMod)   { this.fechaMod = fechaMod; }

    @Override
    public String toString() {
        return "Persona{id=" + idPersona + ", cedula=" + cedula +
               ", nombre=" + getNombreCompleto() + ", edad=" + edad + "}";
    }
}
