interface EmployeeProfile { id:number; name:string; department:string; salary:number }
class Employee implements EmployeeProfile{
 constructor(public id:number,public name:string,public department:string,public salary:number){}
 describe():string{return `${this.id}: ${this.name} (${this.department})`}
}
class Manager extends Employee{
 constructor(id:number,name:string,department:string,salary:number,public teamSize:number){super(id,name,department,salary)}
 override describe(){return super.describe()+` leads ${this.teamSize} people`}
}
const employees:EmployeeProfile[]=[new Employee(1,'Asha Demo','IT',30000),new Manager(2,'Ravi Demo','HR',40000,5)];
function totalSalary(records:EmployeeProfile[]):number{let total=0;for(const record of records){if(record.salary>=0)total+=record.salary}return total}
for(const employee of employees){console.log(employee.name,employee.department,employee.salary)}
console.log('Total:',totalSalary(employees));
