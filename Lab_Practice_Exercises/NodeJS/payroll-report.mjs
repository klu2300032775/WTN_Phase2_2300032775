import {createServer} from 'node:http';
import {createReadStream, createWriteStream} from 'node:fs';
import {mkdir, readFile} from 'node:fs/promises';
import {pipeline} from 'node:stream/promises';
import {Readable} from 'node:stream';
import {join} from 'node:path';
export async function writeReport(folder){
  await mkdir(folder,{recursive:true});
  const file=join(folder,'demo-payroll.csv');
  const rows=['employee,base,allowances,deductions,net\n','DEMO-001,30000,5000,2000,33000\n'];
  await pipeline(Readable.from(rows.map(row=>Buffer.from(row,'utf8'))),createWriteStream(file));
  return file;
}
export function reportServer(file){
  return createServer(async(req,res)=>{
    if(req.method==='GET'&&req.url==='/employees'){
      res.writeHead(200,{'Content-Type':'application/json; charset=utf-8'});
      return res.end(JSON.stringify([{id:1,employeeName:'Demo Employee',department:'Engineering'}]));
    }
    if(req.method!=='GET'||req.url!=='/report'){res.writeHead(404).end('Not found');return;}
    try{
      await readFile(file);
      res.writeHead(200,{'Content-Type':'text/csv; charset=utf-8'});
      await pipeline(createReadStream(file),res);
    }catch{if(!res.headersSent)res.writeHead(500).end('Report unavailable');else res.destroy();}
  });
}
