const BASE = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api').replace(/\/$/, '');
export type User = { username:string; role:string; accessToken:string; tokenType?:string; expiresAt?:string; branchId?:number|null; platformAdmin?:boolean };
export function token(){ return localStorage.getItem('sc_token') || ''; }
export function setSession(user:User){ localStorage.setItem('sc_token',user.accessToken); localStorage.setItem('sc_user',JSON.stringify(user)); }
export function getUser():User|null { try { const x=localStorage.getItem('sc_user'); return x?JSON.parse(x):null; } catch{return null;} }
export function clearSession(){localStorage.removeItem('sc_token');localStorage.removeItem('sc_user');}
export async function api<T=any>(path:string, init:RequestInit={}):Promise<T>{
 const headers = new Headers(init.headers); headers.set('Accept','application/json');
 if(init.body && !(init.body instanceof FormData) && !headers.has('Content-Type')) headers.set('Content-Type','application/json');
 if(token()) headers.set('Authorization',`Bearer ${token()}`);
 const res=await fetch(`${BASE}${path.startsWith('/')?path:`/${path}`}`,{...init,headers});
 if(res.status===204) return undefined as T;
 const type=res.headers.get('content-type')||''; const body=type.includes('application/json')?await res.json():await res.text();
 if(!res.ok){const msg=typeof body==='string'?body:(body.message||body.error||`خطای سرور (${res.status})`); throw new Error(msg);}
 return body as T;
}
export async function login(username:string,password:string){const data=await api<User>('/auth/login',{method:'POST',body:JSON.stringify({username,password})});setSession(data);return data;}
