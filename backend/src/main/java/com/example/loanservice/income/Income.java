package com.example.loanservice.income;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "users")
public class Income {
    @Id
    @Column(name = "national_id", length = 14, nullable = false)
    private String nationalId;

    @Column(name = "monthly_income", precision = 12, scale = 2, nullable = false)
    private BigDecimal monthlyIncome;

    @Column(name = "io_score", precision = 6, scale = 2, nullable = true, insertable = false, updatable = false)
    private BigDecimal ioScore;

    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    public BigDecimal getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(BigDecimal monthlyIncome) { this.monthlyIncome = monthlyIncome; }

    public BigDecimal getIoScore() { return ioScore; }
    public void setIoScore(BigDecimal ioScore) { this.ioScore = ioScore; }
}


