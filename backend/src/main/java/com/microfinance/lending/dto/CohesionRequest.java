package com.microfinance.lending.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CohesionRequest {
    @NotNull(message = "Cohesion score is required")
    @DecimalMin(value = "0.00", message = "Score must be at least 0.00")
    @DecimalMax(value = "10.00", message = "Score must not exceed 10.00")
    private BigDecimal score;

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
