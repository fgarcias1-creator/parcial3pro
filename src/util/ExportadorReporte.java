package util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * UTILIDAD - Exportador de Reportes
 * Genera reportes en CSV y HTML desde los datos de la VIEW vw_reporte_personas.
 * Los archivos se guardan en la carpeta indicada o en el escritorio.
 */
public class ExportadorReporte {

    private static final String[] ENCABEZADOS = {
        "Nombre Completo", "Cédula", "F. Nacimiento", "Edad",
        "Género", "Email", "Teléfono", "Ciudad", "Departamento",
        "Estado", "F. Registro"
    };

    // ── CSV ────────────────────────────────────────────────

    /**
     * Exporta la lista de personas a un archivo CSV.
     * @param datos  Lista de Object[] con 11 columnas (igual que VIEW)
     * @param ruta   Ruta completa del archivo destino
     * @return Mensaje de éxito o error
     */
    public static String exportarCSV(List<Object[]> datos, String ruta) {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(ruta), StandardCharsets.UTF_8))) {

            // BOM para que Excel lo abra correctamente
            pw.print('\uFEFF');
            // Encabezados
            pw.println(String.join(";", ENCABEZADOS));
            // Filas
            for (Object[] fila : datos) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < fila.length; i++) {
                    if (i > 0) sb.append(";");
                    String val = fila[i] == null ? "" : fila[i].toString();
                    // Escapar comillas
                    if (val.contains(";") || val.contains("\"") || val.contains("\n"))
                        val = "\"" + val.replace("\"", "\"\"") + "\"";
                    sb.append(val);
                }
                pw.println(sb);
            }
            return "✔ CSV exportado: " + ruta + "\n(" + datos.size() + " registros)";

        } catch (IOException e) {
            return "✘ Error exportando CSV: " + e.getMessage();
        }
    }

    // ── HTML ───────────────────────────────────────────────

    /**
     * Exporta la lista de personas a un reporte HTML con estilos.
     */
    public static String exportarHTML(List<Object[]> datos, String ruta) {
        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(ruta), StandardCharsets.UTF_8))) {

            pw.println("<!DOCTYPE html>");
            pw.println("<html lang='es'><head><meta charset='UTF-8'>");
            pw.println("<title>Reporte de Personas</title>");
            pw.println("<style>");
            pw.println("  body{font-family:Segoe UI,Arial,sans-serif;margin:30px;background:#f5f5f5;color:#333}");
            pw.println("  h1{color:#1a3c6e;border-bottom:3px solid #1a3c6e;padding-bottom:8px}");
            pw.println("  .meta{font-size:13px;color:#666;margin-bottom:18px}");
            pw.println("  table{width:100%;border-collapse:collapse;background:#fff;");
            pw.println("        box-shadow:0 2px 8px rgba(0,0,0,.1);border-radius:6px;overflow:hidden}");
            pw.println("  th{background:#1a3c6e;color:#fff;padding:10px 12px;text-align:left;font-size:13px}");
            pw.println("  td{padding:9px 12px;font-size:13px;border-bottom:1px solid #e0e0e0}");
            pw.println("  tr:nth-child(even) td{background:#f0f4ff}");
            pw.println("  tr:hover td{background:#dce9ff}");
            pw.println("  .badge-activo{background:#28a745;color:#fff;padding:2px 8px;border-radius:10px;font-size:11px}");
            pw.println("  .badge-inactivo{background:#dc3545;color:#fff;padding:2px 8px;border-radius:10px;font-size:11px}");
            pw.println("  .footer{margin-top:16px;font-size:12px;color:#999;text-align:right}");
            pw.println("</style></head><body>");

            pw.println("<h1>📋 Reporte General de Personas</h1>");
            pw.println("<div class='meta'>Generado: " + fecha + " &nbsp;|&nbsp; Total: <strong>"
                      + datos.size() + "</strong> registros</div>");

            pw.println("<table><thead><tr>");
            for (String h : ENCABEZADOS) pw.println("  <th>" + h + "</th>");
            pw.println("</tr></thead><tbody>");

            for (Object[] fila : datos) {
                pw.println("<tr>");
                for (int i = 0; i < fila.length; i++) {
                    String v = fila[i] == null ? "" : escHtml(fila[i].toString());
                    // Columna "Estado" (índice 9) → badge
                    if (i == 9) {
                        String cls = v.equalsIgnoreCase("Activo") ? "badge-activo" : "badge-inactivo";
                        pw.println("  <td><span class='" + cls + "'>" + v + "</span></td>");
                    } else {
                        pw.println("  <td>" + v + "</td>");
                    }
                }
                pw.println("</tr>");
            }

            pw.println("</tbody></table>");
            pw.println("<div class='footer'>Sistema de Gestión de Personas &mdash; MVC Java + Oracle</div>");
            pw.println("</body></html>");

            return "✔ HTML exportado: " + ruta + "\n(" + datos.size() + " registros)";

        } catch (IOException e) {
            return "✘ Error exportando HTML: " + e.getMessage();
        }
    }

    // ── Helpers ────────────────────────────────────────────

    private static String escHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** Retorna la ruta del escritorio del usuario actual. */
    public static String rutaEscritorio() {
        return System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
    }
}
