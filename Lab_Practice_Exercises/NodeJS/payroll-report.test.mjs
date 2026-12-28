import {test} from 'node:test';
import assert from 'node:assert/strict';
import {mkdtemp,rm,readFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {writeReport,reportServer} from './payroll-report.mjs';
test('writes CSV with stream and serves it using HTTP',async()=>{
 const folder=await mkdtemp(join(tmpdir(),'payroll-'));
 let server;
 try{
   const file=await writeReport(folder);
   const csv=await readFile(file,'utf8');
   assert.match(csv,/DEMO-001,30000,5000,2000,33000/);
   server=reportServer(file);await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
   const base='http://127.0.0.1:'+server.address().port;
   assert.equal(await (await fetch(base+'/report')).text(),csv);
   assert.equal((await fetch(base+'/missing')).status,404);
   assert.equal((await (await fetch(base+'/employees')).json())[0].employeeName,'Demo Employee');
 }finally{if(server)await new Promise(resolve=>server.close(resolve));await rm(folder,{recursive:true,force:true});}
});
