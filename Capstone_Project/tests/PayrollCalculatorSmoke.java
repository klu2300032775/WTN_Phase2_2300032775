import com.wtn.payroll.PayrollCalculator;
import java.math.BigDecimal;
public class PayrollCalculatorSmoke {
 public static void main(String[] args){
  var r=PayrollCalculator.calculate(new BigDecimal("30000.25"),new BigDecimal("5000.50"),new BigDecimal("2000.10"));
  if(!r.gross().equals(new BigDecimal("35000.75"))||!r.net().equals(new BigDecimal("33000.65")))throw new AssertionError("incorrect gross/net");
  reject(()->PayrollCalculator.calculate(BigDecimal.ONE,BigDecimal.ZERO,BigDecimal.TEN));
  reject(()->PayrollCalculator.calculate(new BigDecimal("-1"),BigDecimal.ZERO,BigDecimal.ZERO));
  reject(()->PayrollCalculator.calculate(new BigDecimal("1.001"),BigDecimal.ZERO,BigDecimal.ZERO));
  System.out.println("PASS: gross/net calculation; excessive deduction; negative base; sub-cent precision rejection");
 }
 static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException|ArithmeticException e){return;}throw new AssertionError("invalid input accepted");}
}
