import {afterEach,describe,expect,it,vi} from 'vitest';
import {api,login,rows} from './config';
afterEach(()=>vi.unstubAllGlobals());
describe('local authentication and API client',()=>{
 it('posts credentials to Java auth endpoint without bearer token',async()=>{
  const fetcher=vi.fn().mockResolvedValue(new Response(JSON.stringify({accessToken:'signed-demo-token',expiresIn:1800,user:{id:'test-id',email:'demo@example.test',role:'EMPLOYEE'}}),{status:200}));
  vi.stubGlobal('fetch',fetcher);
  expect((await login('demo@example.test','dummy-password')).user.role).toBe('EMPLOYEE');
  expect(fetcher).toHaveBeenCalledWith(expect.stringContaining('/auth/login'),expect.objectContaining({method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email:'demo@example.test',password:'dummy-password'})}));
 });
 it('uses bearer token for secured records',async()=>{
  const fetcher=vi.fn().mockResolvedValue(new Response(JSON.stringify({content:[{id:1}]}),{status:200}));
  vi.stubGlobal('fetch',fetcher);expect(rows(await api('/employees','test-token'))).toEqual([{id:1}]);
  expect(fetcher).toHaveBeenCalledWith(expect.stringContaining('/employees'),expect.objectContaining({headers:{Authorization:'Bearer test-token'}}));
 });
 it('surfaces structured login errors',async()=>{
  vi.stubGlobal('fetch',vi.fn().mockResolvedValue(new Response(JSON.stringify({message:'Invalid credentials'}),{status:401})));
  await expect(login('demo@example.test','bad')).rejects.toThrow('Invalid credentials');
 });
});
