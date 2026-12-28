package com.wtn.payroll;
import java.math.BigDecimal;
import java.math.RoundingMode;
public final class PayrollCalculator {
 private PayrollCalculator(){}
 public record Result(BigDecimal gross,BigDecimal net){}
 public static Result calculate(BigDecimal base,BigDecimal allowances,BigDecimal deductions){
  if(base==null||allowances==null||deductions==null||base.signum()<0||allowances.signum()<0||deductions.signum()<0)throw new IllegalArgumentException("Salary inputs must be non-negative");
  base=base.setScale(2,RoundingMode.UNNECESSARY);allowances=allowances.setScale(2,RoundingMode.UNNECESSARY);deductions=deductions.setScale(2,RoundingMode.UNNECESSARY);
  BigDecimal gross=base.add(allowances);
  if(deductions.compareTo(gross)>0)throw new IllegalArgumentException("Deductions cannot exceed gross pay");
  return new Result(gross,gross.subtract(deductions));
 }
}
