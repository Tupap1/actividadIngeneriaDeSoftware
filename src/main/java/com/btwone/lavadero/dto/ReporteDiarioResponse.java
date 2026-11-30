package com.btwone.lavadero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteDiarioResponse(LocalDate fecha, long ordenesPagadas, BigDecimal totalVentas) {
}
