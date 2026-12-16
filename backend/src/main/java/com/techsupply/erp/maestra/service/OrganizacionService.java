package com.techsupply.erp.maestra.service;

import com.techsupply.erp.maestra.api.dto.*;
import com.techsupply.erp.maestra.domain.*;
import com.techsupply.erp.maestra.repository.*;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import com.techsupply.erp.shared.web.PageResponse;
import com.techsupply.erp.shared.web.SearchSpecification;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrganizacionService {

    private final SedeRepository sedeRepo;
    private final DepartamentoRepository deptoRepo;
    private final AlmacenRepository almacenRepo;
    private final RutaEntregaRepository rutaRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;

    public OrganizacionService(SedeRepository sedeRepo,
                               DepartamentoRepository deptoRepo,
                               AlmacenRepository almacenRepo,
                               RutaEntregaRepository rutaRepo,
                               AuthPort authPort,
                               CrudSupport crudSupport) {
        this.sedeRepo = sedeRepo;
        this.deptoRepo = deptoRepo;
        this.almacenRepo = almacenRepo;
        this.rutaRepo = rutaRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
    }

    private UUID sedeScopeOrNull() {
        AuthenticatedUser user = authPort.getCurrentUser();
        if (user != null && !user.hasRole("ADMIN") && user.sedeId() != null) {
            return user.sedeId();
        }
        return null;
    }

    // --- SEDES ---
    @Transactional(readOnly = true)
    public PageResponse<SedeResponse> listarSedes(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:SEDE:READ");
        UUID sedeScope = sedeScopeOrNull();
        Specification<Sede> spec = Specification
                .where(SearchSpecification.<Sede>textSearch(search, "nombre", "tipo", "direccion"))
                .and(SearchSpecification.equalsUuid("id", sedeScope))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(sedeRepo, spec, page, size, Sort.by("nombre").ascending(), this::toSedeResponse);
    }

    @Transactional(readOnly = true)
    public SedeResponse obtenerSede(UUID id) {
        authPort.requirePermission("MAESTRA:SEDE:READ");
        authPort.requireSedeAccess(id);
        return crudSupport.obtenerPorId(sedeRepo, id, "Sede no encontrada: " + id, this::toSedeResponse);
    }

    @Transactional
    public SedeResponse crearSede(SedeRequest req, String ip) {
        authPort.requirePermission("MAESTRA:SEDE:CREATE");
        String nombre = req.nombre().trim();
        if (sedeRepo.existsByNombre(nombre)) {
            throw new BusinessException("Ya existe una sede con el nombre: " + nombre);
        }
        Sede s = new Sede();
        s.setNombre(nombre);
        s.setTipo(req.tipo().trim());
        s.setDireccion(req.direccion().trim());
        return crudSupport.guardarYAuditar(
                sedeRepo, s, Sede::getId, "SEDE", "CREATE",
                null, Map.of("nombre", nombre, "tipo", s.getTipo()), ip, this::toSedeResponse
        );
    }

    @Transactional
    public SedeResponse actualizarSede(UUID id, SedeRequest req, String ip) {
        authPort.requirePermission("MAESTRA:SEDE:UPDATE");
        authPort.requireSedeAccess(id);
        Sede s = sedeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + id));
        String nombre = req.nombre().trim();
        if (sedeRepo.existsByNombreAndIdNot(nombre, id)) {
            throw new BusinessException("Ya existe otra sede con el nombre: " + nombre);
        }
        Map<String, Object> anterior = Map.of("nombre", s.getNombre(), "tipo", s.getTipo(), "direccion", s.getDireccion());
        s.setNombre(nombre);
        s.setTipo(req.tipo().trim());
        s.setDireccion(req.direccion().trim());
        return crudSupport.guardarYAuditar(
                sedeRepo, s, Sede::getId, "SEDE", "UPDATE",
                anterior, Map.of("nombre", nombre, "tipo", s.getTipo(), "direccion", s.getDireccion()), ip, this::toSedeResponse
        );
    }

    @Transactional
    public void desactivarSede(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:SEDE:DELETE");
        authPort.requireSedeAccess(id);
        crudSupport.bajaLogica(
                sedeRepo, id, "Sede no encontrada: " + id,
                Sede::isActivo, s -> s.setActivo(false), "SEDE", ip
        );
    }

    // --- DEPARTAMENTOS ---
    @Transactional(readOnly = true)
    public PageResponse<DepartamentoResponse> listarDepartamentos(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:DEPARTAMENTO:READ");
        UUID sedeScope = sedeScopeOrNull();
        Specification<Departamento> spec = Specification
                .where(SearchSpecification.<Departamento>textSearch(search, "nombre"))
                .and(SearchSpecification.equalsUuid("sedeId", sedeScope))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(deptoRepo, spec, page, size, Sort.by("nombre").ascending(), this::toDeptoResponse);
    }

    @Transactional(readOnly = true)
    public DepartamentoResponse obtenerDepartamento(UUID id) {
        authPort.requirePermission("MAESTRA:DEPARTAMENTO:READ");
        Departamento d = deptoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + id));
        authPort.requireSedeAccess(d.getSedeId());
        return toDeptoResponse(d);
    }

    @Transactional
    public DepartamentoResponse crearDepartamento(DepartamentoRequest req, String ip) {
        authPort.requirePermission("MAESTRA:DEPARTAMENTO:CREATE");
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + req.sedeId()));
        if (!sede.isActivo()) {
            throw new BusinessException("No se puede crear un departamento en una sede inactiva");
        }
        authPort.requireSedeAccess(req.sedeId());

        String nombre = req.nombre().trim();
        if (deptoRepo.existsBySedeIdAndNombre(req.sedeId(), nombre)) {
            throw new BusinessException("Ya existe el departamento '" + nombre + "' en esa sede");
        }
        Departamento d = new Departamento();
        d.setSedeId(req.sedeId());
        d.setNombre(nombre);
        return crudSupport.guardarYAuditar(
                deptoRepo, d, Departamento::getId, "DEPARTAMENTO", "CREATE",
                null, Map.of("nombre", nombre, "sedeId", req.sedeId().toString()), ip, this::toDeptoResponse
        );
    }

    @Transactional
    public DepartamentoResponse actualizarDepartamento(UUID id, DepartamentoRequest req, String ip) {
        authPort.requirePermission("MAESTRA:DEPARTAMENTO:UPDATE");
        Departamento d = deptoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + id));
        authPort.requireSedeAccess(d.getSedeId());
        authPort.requireSedeAccess(req.sedeId());

        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + req.sedeId()));
        if (!sede.isActivo()) {
            throw new BusinessException("La sede seleccionada está inactiva");
        }
        String nombre = req.nombre().trim();
        if (deptoRepo.existsBySedeIdAndNombreAndIdNot(req.sedeId(), nombre, id)) {
            throw new BusinessException("Ya existe otro departamento '" + nombre + "' en esa sede");
        }
        Map<String, Object> anterior = Map.of("nombre", d.getNombre(), "sedeId", d.getSedeId().toString());
        d.setSedeId(req.sedeId());
        d.setNombre(nombre);
        return crudSupport.guardarYAuditar(
                deptoRepo, d, Departamento::getId, "DEPARTAMENTO", "UPDATE",
                anterior, Map.of("nombre", nombre, "sedeId", req.sedeId().toString()), ip, this::toDeptoResponse
        );
    }

    @Transactional
    public void desactivarDepartamento(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:DEPARTAMENTO:DELETE");
        Departamento d = deptoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado: " + id));
        authPort.requireSedeAccess(d.getSedeId());
        crudSupport.bajaLogica(
                deptoRepo, id, "Departamento no encontrado: " + id,
                Departamento::isActivo, dep -> dep.setActivo(false), "DEPARTAMENTO", ip
        );
    }

    // --- ALMACENES ---
    @Transactional(readOnly = true)
    public PageResponse<AlmacenResponse> listarAlmacenes(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:ALMACEN:READ");
        UUID sedeScope = sedeScopeOrNull();
        Specification<Almacen> spec = Specification
                .where(SearchSpecification.<Almacen>textSearch(search, "codigo", "nombre", "direccion"))
                .and(SearchSpecification.equalsUuid("sedeId", sedeScope))
                .and(SearchSpecification.isTrue("activo", soloActivos));
        return crudSupport.listarPaginado(almacenRepo, spec, page, size, Sort.by("codigo").ascending(), this::toAlmacenResponse);
    }

    @Transactional(readOnly = true)
    public AlmacenResponse obtenerAlmacen(UUID id) {
        authPort.requirePermission("MAESTRA:ALMACEN:READ");
        Almacen a = almacenRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + id));
        authPort.requireSedeAccess(a.getSedeId());
        return toAlmacenResponse(a);
    }

    @Transactional
    public AlmacenResponse crearAlmacen(AlmacenRequest req, String ip) {
        authPort.requirePermission("MAESTRA:ALMACEN:CREATE");
        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + req.sedeId()));
        if (!sede.isActivo()) {
            throw new BusinessException("No se puede crear un almacén en una sede inactiva");
        }
        authPort.requireSedeAccess(req.sedeId());

        String codigo = req.codigo().trim().toUpperCase();
        if (almacenRepo.existsByCodigo(codigo)) {
            throw new BusinessException("Ya existe un almacén con el código: " + codigo);
        }
        Almacen a = new Almacen();
        a.setSedeId(req.sedeId());
        a.setCodigo(codigo);
        a.setNombre(req.nombre().trim());
        a.setDireccion(req.direccion().trim());
        return crudSupport.guardarYAuditar(
                almacenRepo, a, Almacen::getId, "ALMACEN", "CREATE",
                null, Map.of("codigo", codigo, "nombre", a.getNombre()), ip, this::toAlmacenResponse
        );
    }

    @Transactional
    public AlmacenResponse actualizarAlmacen(UUID id, AlmacenRequest req, String ip) {
        authPort.requirePermission("MAESTRA:ALMACEN:UPDATE");
        Almacen a = almacenRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + id));
        authPort.requireSedeAccess(a.getSedeId());
        authPort.requireSedeAccess(req.sedeId());

        Sede sede = sedeRepo.findById(req.sedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada: " + req.sedeId()));
        if (!sede.isActivo()) {
            throw new BusinessException("La sede seleccionada está inactiva");
        }
        String codigo = req.codigo().trim().toUpperCase();
        if (almacenRepo.existsByCodigoAndIdNot(codigo, id)) {
            throw new BusinessException("Ya existe otro almacén con el código: " + codigo);
        }
        Map<String, Object> anterior = Map.of("codigo", a.getCodigo(), "nombre", a.getNombre(), "direccion", a.getDireccion());
        a.setSedeId(req.sedeId());
        a.setCodigo(codigo);
        a.setNombre(req.nombre().trim());
        a.setDireccion(req.direccion().trim());
        return crudSupport.guardarYAuditar(
                almacenRepo, a, Almacen::getId, "ALMACEN", "UPDATE",
                anterior, Map.of("codigo", codigo, "nombre", a.getNombre()), ip, this::toAlmacenResponse
        );
    }

    @Transactional
    public void desactivarAlmacen(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:ALMACEN:DELETE");
        Almacen a = almacenRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + id));
        authPort.requireSedeAccess(a.getSedeId());
        crudSupport.bajaLogica(
                almacenRepo, id, "Almacén no encontrado: " + id,
                Almacen::isActivo, alm -> alm.setActivo(false), "ALMACEN", ip
        );
    }

    // --- RUTAS DE ENTREGA ---
    @Transactional(readOnly = true)
    public PageResponse<RutaEntregaResponse> listarRutas(int page, int size, String search, Boolean soloActivos) {
        authPort.requirePermission("MAESTRA:RUTA:READ");
        UUID sedeScope = sedeScopeOrNull();
        Specification<RutaEntrega> spec = Specification
                .where(SearchSpecification.<RutaEntrega>textSearch(search, "nombre", "zona"))
                .and(SearchSpecification.isTrue("activa", soloActivos));
        if (sedeScope != null) {
            List<UUID> almacenIds = almacenRepo.findBySedeId(sedeScope).stream().map(Almacen::getId).toList();
            spec = spec.and((root, query, cb) -> almacenIds.isEmpty() ? cb.disjunction() : root.get("almacenId").in(almacenIds));
        }
        return crudSupport.listarPaginado(rutaRepo, spec, page, size, Sort.by("nombre").ascending(), this::toRutaResponse);
    }

    @Transactional(readOnly = true)
    public RutaEntregaResponse obtenerRuta(UUID id) {
        authPort.requirePermission("MAESTRA:RUTA:READ");
        RutaEntrega r = rutaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada: " + id));
        Almacen alm = almacenRepo.findById(r.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + r.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());
        return toRutaResponse(r);
    }

    @Transactional
    public RutaEntregaResponse crearRuta(RutaEntregaRequest req, String ip) {
        authPort.requirePermission("MAESTRA:RUTA:CREATE");
        Almacen almacen = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almacen.isActivo()) {
            throw new BusinessException("No se puede crear una ruta en un almacén inactivo");
        }
        authPort.requireSedeAccess(almacen.getSedeId());

        RutaEntrega r = new RutaEntrega();
        r.setAlmacenId(req.almacenId());
        r.setNombre(req.nombre().trim());
        r.setZona(req.zona().trim());
        r.setTiempoEstimadoHrs(req.tiempoEstimadoHrs());
        return crudSupport.guardarYAuditar(
                rutaRepo, r, RutaEntrega::getId, "RUTA_ENTREGA", "CREATE",
                null, Map.of("nombre", r.getNombre(), "zona", r.getZona()), ip, this::toRutaResponse
        );
    }

    @Transactional
    public RutaEntregaResponse actualizarRuta(UUID id, RutaEntregaRequest req, String ip) {
        authPort.requirePermission("MAESTRA:RUTA:UPDATE");
        RutaEntrega r = rutaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada: " + id));
        Almacen almActual = almacenRepo.findById(r.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + r.getAlmacenId()));
        authPort.requireSedeAccess(almActual.getSedeId());

        Almacen almNuevo = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almNuevo.isActivo()) {
            throw new BusinessException("El almacén seleccionado está inactivo");
        }
        authPort.requireSedeAccess(almNuevo.getSedeId());

        Map<String, Object> anterior = Map.of("nombre", r.getNombre(), "zona", r.getZona(), "tiempoEstimadoHrs", r.getTiempoEstimadoHrs());
        r.setAlmacenId(req.almacenId());
        r.setNombre(req.nombre().trim());
        r.setZona(req.zona().trim());
        r.setTiempoEstimadoHrs(req.tiempoEstimadoHrs());
        return crudSupport.guardarYAuditar(
                rutaRepo, r, RutaEntrega::getId, "RUTA_ENTREGA", "UPDATE",
                anterior, Map.of("nombre", r.getNombre(), "zona", r.getZona()), ip, this::toRutaResponse
        );
    }

    @Transactional
    public void desactivarRuta(UUID id, String ip) {
        authPort.requirePermission("MAESTRA:RUTA:DELETE");
        RutaEntrega r = rutaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada: " + id));
        Almacen alm = almacenRepo.findById(r.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + r.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());
        crudSupport.bajaLogica(
                rutaRepo, id, "Ruta no encontrada: " + id,
                RutaEntrega::isActiva, ruta -> ruta.setActiva(false), "RUTA_ENTREGA", ip
        );
    }

    private SedeResponse toSedeResponse(Sede s) {
        return new SedeResponse(s.getId(), s.getNombre(), s.getTipo(), s.getDireccion(), s.isActivo(), s.getCreadoEn());
    }

    private DepartamentoResponse toDeptoResponse(Departamento d) {
        return new DepartamentoResponse(d.getId(), d.getSedeId(), d.getNombre(), d.isActivo());
    }

    private AlmacenResponse toAlmacenResponse(Almacen a) {
        return new AlmacenResponse(a.getId(), a.getSedeId(), a.getCodigo(), a.getNombre(), a.getDireccion(), a.isActivo());
    }

    private RutaEntregaResponse toRutaResponse(RutaEntrega r) {
        return new RutaEntregaResponse(r.getId(), r.getAlmacenId(), r.getNombre(), r.getZona(), r.getTiempoEstimadoHrs(), r.isActiva());
    }
}
