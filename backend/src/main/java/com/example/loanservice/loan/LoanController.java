package com.example.loanservice.loan;

import com.example.loanservice.income.Income;
import com.example.loanservice.income.IncomeRepository;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@RestController
@RequestMapping("/api/loan")
public class LoanController {
    private final IncomeRepository incomeRepository;

    public LoanController(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public record LoanQuoteResponse(String nationalId, BigDecimal monthlyIncome, BigDecimal ioScore, BigDecimal maxLoan) {}

    @GetMapping("/quote/{nationalId}")
    @ResponseStatus(HttpStatus.OK)
    public LoanQuoteResponse quote(
            @PathVariable("nationalId")
            @Pattern(regexp = "^\\d{14}$", message = "national_id must be 14 digits") String nationalId
    ) {
        Optional<Income> incomeOpt = incomeRepository.findById(nationalId);
        Income income = incomeOpt.orElseThrow(() -> new IllegalArgumentException("National ID not found"));

        BigDecimal monthlyIncome = income.getMonthlyIncome();
        BigDecimal ioScore = computeIoScore(monthlyIncome);
        BigDecimal maxLoan = computeMaxLoan(monthlyIncome, ioScore);

        return new LoanQuoteResponse(nationalId, monthlyIncome, ioScore, maxLoan);
    }

    private BigDecimal computeIoScore(BigDecimal monthlyIncome) {
        // ROUND((monthly_income / 150000.0) * 900 + 100, 2)
        BigDecimal base = monthlyIncome.divide(new BigDecimal("150000.0"), 8, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("900"))
                .add(new BigDecimal("100"));
        return base.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeMaxLoan(BigDecimal monthlyIncome, BigDecimal ioScore) {
        // Example policy: max monthly installment = 35% of income
        // Max loan assuming 36 months and flat estimation factor 28 (approx for rate) as placeholder
        BigDecimal maxInstallment = monthlyIncome.multiply(new BigDecimal("0.35"));
        BigDecimal factor = new BigDecimal("28");
        // Optionally scale by ioScore: normalize (100..1000) -> (0.5..1.5)
        BigDecimal scoreScale = ioScore.subtract(new BigDecimal("100"))
                .divide(new BigDecimal("900"), 8, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("1.0"))
                .add(new BigDecimal("0.5"));
        BigDecimal principal = maxInstallment.multiply(factor).multiply(scoreScale);
        return principal.setScale(2, RoundingMode.HALF_UP);
    }
}


