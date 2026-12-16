package com.techsupply.erp.rrhh.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AsistenciaRequest(
        @NotNull UUID empleadoId,
        @NotNull LocalDate fecha,
        LocalTime horaEntrada,
        LocalTime horaSalida,
        @NotBlank @Pattern(regexp = "NORMAL|RETARDO|FALTA|INCAPACIDAD") String tipoIncidencia
) {
}
