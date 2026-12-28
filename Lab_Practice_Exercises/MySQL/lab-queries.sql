-- Development only. Run after the microservices have created the tables.
USE employeedb;
SELECT id, employee_name, department, designation FROM employees ORDER BY employee_name;
SELECT department, COUNT(*) AS employee_count FROM employees GROUP BY department;
SELECT id, employee_name, monthly_base_salary FROM employees WHERE monthly_base_salary > 30000;
USE payrolldb;
SELECT pay_month, SUM(gross_salary) AS gross_total, SUM(net_salary) AS net_total
FROM payroll_records GROUP BY pay_month ORDER BY pay_month;
SELECT employee_id, pay_month FROM payroll_records WHERE net_salary <> gross_salary - deductions;
