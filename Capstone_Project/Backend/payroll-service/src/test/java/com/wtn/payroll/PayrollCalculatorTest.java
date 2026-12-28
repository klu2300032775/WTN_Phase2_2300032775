package com.wtn.payroll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class PayrollCalculatorTest {
 @Test void calculatesGrossAndNet(){var r=PayrollCalculator.calculate(new BigDecimal("30000"),new BigDecimal("5000"),new BigDecimal("2000"));assertEquals(new BigDecimal("35000.00"),r.gross());assertEquals(new BigDecimal("33000.00"),r.net());}
 @Test void rejectsNegative(){assertThrows(IllegalArgumentException.class,()->PayrollCalculator.calculate(new BigDecimal("-1"),BigDecimal.ZERO,BigDecimal.ZERO));}
 @Test void rejectsExcessDeductions(){assertThrows(IllegalArgumentException.class,()->PayrollCalculator.calculate(BigDecimal.ONE,BigDecimal.ZERO,BigDecimal.TEN));}
}
