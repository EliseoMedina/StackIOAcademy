package com.stackio.academy.controlador;

import com.stackio.academy.modelo.ReporteConversion;
import com.stackio.academy.servicio.CampanaService;
import com.stackio.academy.servicio.ReporteService;
import com.stackio.academy.servicio.impl.CampanaServiceImpl;
import com.stackio.academy.servicio.impl.ReporteServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Controlador MVC para reportes de conversión por campaña y exportación a CSV UTF-8.
 */
@WebServlet(name = "ReporteController", urlPatterns = {"/reportes"})
public class ReporteController extends HttpServlet {

    private transient ReporteService reporteService;
    private transient CampanaService campanaService;

    @Override
    public void init() {
        this.reporteService = new ReporteServiceImpl();
        this.campanaService = new CampanaServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String canal = req.getParameter("canal");
        String exportar = req.getParameter("exportar");

        try {
            List<ReporteConversion> filas = reporteService.obtenerReporteConversion(canal);
            if ("csv".equalsIgnoreCase(exportar)) {
                exportarCsv(resp, filas);
                return;
            }
            req.setAttribute("reportes", filas);
            req.setAttribute("canales", campanaService.listarCanales());
            req.setAttribute("canalSeleccionado", canal == null ? "" : canal.trim());
        } catch (RuntimeException e) {
            req.setAttribute("error", "Error al generar el reporte de conversión: " + e.getMessage());
        }

        req.getRequestDispatcher("/reportes.jsp").forward(req, resp);
    }

    private void exportarCsv(HttpServletResponse resp, List<ReporteConversion> filas) throws IOException {
        String contenidoCsv = reporteService.generarCsv(filas);
        byte[] bytesUtf8 = ("\uFEFF" + contenidoCsv).getBytes(StandardCharsets.UTF_8);

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"reporte-conversion-campanas.csv\"");
        resp.setContentLength(bytesUtf8.length);
        resp.getOutputStream().write(bytesUtf8);
    }
}
