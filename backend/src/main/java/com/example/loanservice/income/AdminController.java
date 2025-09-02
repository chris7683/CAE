package com.example.loanservice.income;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/admin/incomes")
@Validated
public class AdminController {
    private final IncomeRepository incomeRepository;

    public AdminController(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public record UpsertIncomeRequest(
            @NotBlank
            @Pattern(regexp = "^\\d{14}$", message = "national_id must be 14 digits")
            String nationalId,
            @NotNull @PositiveOrZero BigDecimal monthlyIncome
    ) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Income createOrUpdate(@Valid @RequestBody UpsertIncomeRequest request) {
        Income income = new Income();
        income.setNationalId(request.nationalId());
        income.setMonthlyIncome(request.monthlyIncome());
        // io_score is computed by DB generated column or to be set by service if needed
        return incomeRepository.save(income);
    }
}


