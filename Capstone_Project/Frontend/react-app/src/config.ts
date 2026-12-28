export const base=import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api';
export type Role='ADMIN'|'HR'|'EMPLOYEE';
export type Profile={id:string;role:Role};
export type UserAccount=Profile&{email:string};
export type Session={accessToken:string;expiresIn:number;user:UserAccount};
export type RecordData={id?:number;[key:string]:unknown};
export async function api<T>(path:string,token:string,method='GET',body?:RecordData):Promise<T>{
 const headers:Record<string,string>={};
 if(token)headers.Authorization='Bearer '+token;
 if(body!==undefined)headers['Content-Type']='application/json';
 const res=await fetch(base+path,{method,headers,body:body===undefined?undefined:JSON.stringify(body)});
 if(!res.ok){const detail=await res.text();let message=detail;try{const data=JSON.parse(detail);message=data.message||Object.entries(data).map(([k,v])=>k+': '+v).join(', ')}catch{}throw new Error(message||'Request failed ('+res.status+')')}
 return res.status===204?undefined as T:res.json() as Promise<T>;
}
export function login(email:string,password:string){return api<Session>('/auth/login','','POST',{email,password})}
export function rows(data:unknown):RecordData[]{if(Array.isArray(data))return data;if(data&&typeof data==='object'&&'content' in data&&Array.isArray(data.content))return data.content;return []}
