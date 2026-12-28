import React,{useEffect,useRef,useState} from 'react';

type DemoEmployee={id:number;name:string;department:string;salary:number};
const demo:DemoEmployee[]=[
 {id:1,name:'Asha Demo',department:'Engineering',salary:30000},
 {id:2,name:'Ravi Demo',department:'Finance',salary:40000},
 {id:3,name:'Meera Demo',department:'HR',salary:35000},
 {id:4,name:'Vikram Demo',department:'Engineering',salary:38000},
 {id:5,name:'Nisha Demo',department:'Operations',salary:32000}
];
function EmployeeCard({employee}:{employee:DemoEmployee}){
 return <article className="panel"><strong>{employee.name}</strong><p>{employee.department} · ₹{employee.salary.toLocaleString('en-IN')}</p></article>;
}
function EmployeeList({employees}:{employees:DemoEmployee[]}){return <div>{employees.map(employee=><EmployeeCard key={employee.id} employee={employee}/>)}</div>}
function DepartmentList({departments}:{departments:string[]}){return <ul>{departments.map(department=><li key={department}>{department}</li>)}</ul>}
function withLogger<P extends object>(Wrapped:React.ComponentType<P>){
 return function Logged(props:P){useEffect(()=>{console.info('Mounted',Wrapped.displayName||Wrapped.name);return()=>console.info('Unmounted',Wrapped.displayName||Wrapped.name)},[]);return <Wrapped {...props}/>};
}
const LoggedEmployees=withLogger(EmployeeList);
const LoggedDepartments=withLogger(DepartmentList);
function SearchProvider({children}:{children:(value:string,set:(value:string)=>void)=>React.ReactNode}){
 const [search,set]=useState('');return <>{children(search,set)}</>;
}
class LifecycleDemo extends React.Component<{count:number}>{
 componentDidMount(){console.info('Class mounted')}
 componentDidUpdate(){console.info('Class updated')}
 componentWillUnmount(){console.info('Class unmounted')}
 render(){return <p>Class count: {this.props.count}</p>}
}
export default function ReactLab(){
 const [count,setCount]=useState(0),[base,setBase]=useState(30000),[allow,setAllow]=useState(5000),[deduct,setDeduct]=useState(2000);
 const focus=useRef<HTMLInputElement>(null),uncontrolled=useRef<HTMLInputElement>(null);
 const [name,setName]=useState(''),[employeeNumber,setNumber]=useState(''),[email,setEmail]=useState(''),[department,setDepartment]=useState(''),[submission,setSubmission]=useState('');
 useEffect(()=>{console.info('Hook count',count);return()=>console.info('Hook cleanup',count)},[count]);
 return <main><h1>React learning lab</h1><p>All records are fictional and remain in this page.</p><section className="panel"><h2>State, refs and lifecycle</h2><button onClick={()=>setCount(count+1)}>Count: {count}</button><LifecycleDemo count={count}/><label>Focus example<input ref={focus}/></label><button onClick={()=>focus.current?.focus()}>Focus input</button></section><section className="panel"><h2>Payroll calculator</h2><label>Base salary<input type="number" min="0" value={base} onChange={e=>setBase(Number(e.target.value))}/></label><label>Allowances<input type="number" min="0" value={allow} onChange={e=>setAllow(Number(e.target.value))}/></label><label>Deductions<input type="number" min="0" value={deduct} onChange={e=>setDeduct(Number(e.target.value))}/></label><p>{base<0||allow<0||deduct<0||deduct>base+allow?'Invalid amounts':`Gross ₹${base+allow} · Net ₹${base+allow-deduct}`}</p></section><section className="panel"><h2>Controlled and uncontrolled forms</h2><form onSubmit={e=>{e.preventDefault();setSubmission(JSON.stringify({name,employeeNumber,email,department,note:uncontrolled.current?.value}))}}><label>Name<input required value={name} onChange={e=>setName(e.target.value)}/></label><label>Employee number<input required pattern="[A-Za-z0-9-]{2,20}" value={employeeNumber} onChange={e=>setNumber(e.target.value)}/></label><label>Email<input type="email" required value={email} onChange={e=>setEmail(e.target.value)}/></label><label>Department<input required value={department} onChange={e=>setDepartment(e.target.value)}/></label><label>Optional note<input ref={uncontrolled}/></label><button>Submit sample</button></form>{submission&&<pre>{submission}</pre>}</section><section className="panel"><h2>Render props and higher-order components</h2><SearchProvider>{(search,set)=><><input aria-label="Search example employees" value={search} onChange={e=>set(e.target.value)}/><LoggedEmployees employees={demo.filter(e=>e.name.toLowerCase().includes(search.toLowerCase()))}/></>}</SearchProvider><LoggedDepartments departments={[...new Set(demo.map(e=>e.department))]}/></section></main>;
}
