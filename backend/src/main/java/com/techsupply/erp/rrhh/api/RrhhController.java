package com.techsupply.erp.rrhh.api;

import com.techsupply.erp.rrhh.api.dto.*;
import com.techsupply.erp.rrhh.service.AsistenciaVacacionesService;
import com.techsupply.erp.rrhh.service.EmpleadoService;
import com.techsupply.erp.rrhh.service.NominaService;
import com.techsupply.erp.shared.web.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rrhh")
public class RrhhController {

    private final EmpleadoService empleadoService;
    private final AsistenciaVacacionesService asistenciaVacacionesService;
    private final NominaService nominaService;

    public RrhhController(EmpleadoService empleadoService,
                          AsistenciaVacacionesService asistenciaVacacionesService,
                          NominaService nominaService) {
        this.empleadoService = empleadoService;
        this.asistenciaVacacionesService = asistenciaVacacionesService;
        this.nominaService = nominaService;
    }

    @GetMapping("/empleados")
    public PageResponse<EmpleadoResponse> listarEmpleados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean activo) {
        return empleadoService.listar(page, size, search, activo);
    }

    @PostMapping("/empleados")
    @ResponseStatus(HttpStatus.CREATED)
    public EmpleadoResponse crearEmpleado(@Valid @RequestBody EmpleadoRequest req, HttpServletRequest http) {
        return empleadoService.crear(req, http.getRemoteAddr());
    }

    @PutMapping("/empleados/{id}")
    public EmpleadoResponse actualizarEmpleado(
            @PathVariable UUID id,
            @Valid @RequestBody EmpleadoUpdateRequest req,
            HttpServletRequest http) {
        return empleadoService.actualizar(id, req, http.getRemoteAddr());
    }

    @GetMapping("/empleados/{id}/historial")
    public List<HistorialLaboralResponse> historialEmpleado(@PathVariable UUID id) {
        return empleadoService.historial(id);
    }

    @GetMapping("/asistencias")
    public PageResponse<AsistenciaResponse> listarAsistencias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID empleadoId) {
        return asistenciaVacacionesService.listarAsistencias(page, size, empleadoId);
    }

    @PostMapping("/asistencias")
    @ResponseStatus(HttpStatus.CREATED)
    public AsistenciaResponse registrarAsistencia(@Valid @RequestBody AsistenciaRequest req, HttpServletRequest http) {
        return asistenciaVacacionesService.registrarAsistencia(req, http.getRemoteAddr());
    }

    @GetMapping("/vacaciones")
    public PageResponse<VacacionesResponse> listarVacaciones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return asistenciaVacacionesService.listarVacaciones(page, size, estado);
    }

    @PostMapping("/vacaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public VacacionesResponse solicitarVacaciones(@Valid @RequestBody VacacionesRequest req, HttpServletRequest http) {
        return asistenciaVacacionesService.solicitarVacaciones(req, http.getRemoteAddr());
    }

    @PostMapping("/vacaciones/{id}/aprobar")
    public VacacionesResponse aprobarVacaciones(@PathVariable UUID id, HttpServletRequest http) {
        return asistenciaVacacionesService.aprobarVacaciones(id, http.getRemoteAddr());
    }

    @PostMapping("/vacaciones/{id}/rechazar")
    public VacacionesResponse rechazarVacaciones(@PathVariable UUID id, HttpServletRequest http) {
        return asistenciaVacacionesService.rechazarVacaciones(id, http.getRemoteAddr());
    }

    @GetMapping("/nominas")
    public PageResponse<NominaResponse> listarNominas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return nominaService.listar(page, size, estado);
    }

    @PostMapping("/nominas/borrador")
    @ResponseStatus(HttpStatus.CREATED)
    public NominaResponse generarBorrador(@Valid @RequestBody GenerarNominaRequest req, HttpServletRequest http) {
        return nominaService.generarBorrador(req, http.getRemoteAddr());
    }

    @PostMapping("/nominas/{id}/confirmar")
    public NominaResponse confirmarNomina(@PathVariable UUID id, HttpServletRequest http) {
        return nominaService.confirmar(id, http.getRemoteAddr());
    }

    @PostMapping("/nominas/{id}/pagar")
    @ResponseStatus(HttpStatus.CREATED)
    public PagoNominaResponse pagarNomina(
            @PathVariable UUID id,
            @Valid @RequestBody PagarNominaRequest req,
            HttpServletRequest http) {
        return nominaService.pagar(id, req, http.getRemoteAddr());
    }
}
