CREATE TABLE IF NOT EXISTS public.incomes (
    national_id CHAR(14) PRIMARY KEY,
    monthly_income NUMERIC(12,2) NOT NULL,
    io_score NUMERIC(6,2) GENERATED ALWAYS AS (
        ROUND(((monthly_income / 150000.0) * 900 + 100), 2)
    ) STORED
);

CREATE INDEX IF NOT EXISTS idx_incomes_income ON public.incomes (monthly_income);


