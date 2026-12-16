package com.techsupply.erp.shared.crud;

import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

@Component
public class CrudSupport {

    private final AuthPort authPort;
    private final AuditLoggerPort auditLogger;

    public CrudSupport(AuthPort authPort, AuditLoggerPort auditLogger) {
        this.authPort = authPort;
        this.auditLogger = auditLogger;
    }

    public <E, RES> PageResponse<RES> listarPaginado(
            JpaSpecificationExecutor<E> repo,
            Specification<E> spec,
            int page,
            int size,
            Sort sort,
            Function<E, RES> mapper
    ) {
        Pageable pageable = PageResponse.toPageable(page, size, sort);
        Page<RES> mapped = repo.findAll(spec, pageable).map(mapper);
        return PageResponse.of(mapped);
    }

    public <E> E buscarOError(JpaRepository<E, UUID> repo, UUID id, String notFoundMessage) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException(notFoundMessage));
    }

    public <E, RES> RES obtenerPorId(
            JpaRepository<E, UUID> repo,
            UUID id,
            String notFoundMessage,
            Function<E, RES> mapper
    ) {
        return mapper.apply(buscarOError(repo, id, notFoundMessage));
    }

    public <E, RES> RES guardarYAuditar(
            JpaRepository<E, UUID> repo,
            E entity,
            Function<E, UUID> idExtractor,
            String entidad,
            String accion,
            Map<String, Object> valorAnterior,
            Map<String, Object> valorNuevo,
            String ip,
            Function<E, RES> mapper
    ) {
        E saved = repo.save(entity);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                entidad,
                idExtractor.apply(saved),
                accion,
                valorAnterior,
                valorNuevo,
                ip
        );
        return mapper.apply(saved);
    }

    public <E> void bajaLogica(
            JpaRepository<E, UUID> repo,
            UUID id,
            String notFoundMessage,
            Predicate<E> isActive,
            Consumer<E> deactivate,
            String entidad,
            String ip
    ) {
        E entity = buscarOError(repo, id, notFoundMessage);
        if (!isActive.test(entity)) {
            throw new BusinessException("El registro ya se encuentra inactivo");
        }
        deactivate.accept(entity);
        repo.save(entity);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                entidad,
                id,
                "DEACTIVATE",
                Map.of("activo", true),
                Map.of("activo", false),
                ip
        );
    }
}
