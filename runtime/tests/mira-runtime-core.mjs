import fs from 'node:fs';
import assert from 'node:assert/strict';
const wasmPath=process.argv[2];
if(!wasmPath) throw new Error('usage: node runtime/tests/mira-runtime-core.mjs path/to/hsll-private-rc.wasm');
const bytes=fs.readFileSync(wasmPath);
assert(WebAssembly.validate(bytes));
const module=new WebAssembly.Module(bytes);
assert.deepEqual(WebAssembly.Module.imports(module),[]);
const expected=['compile_source','compile_source_folded','run','get_result','source_reset','source_push'];
assert.deepEqual(WebAssembly.Module.exports(module).map(x=>x.name).sort(),expected.sort());
function execute(source,folded=false){
 const e=new WebAssembly.Instance(module).exports;
 assert.equal(e.source_reset(),1);
 for(const byte of Buffer.from(source,'ascii')) assert.equal(e.source_push(byte),1);
 assert(e[folded?'compile_source_folded':'compile_source']()>0,`compile failed: ${source}`);
 assert.equal(e.run(),1,`run failed: ${source}`);
 return Number(e.get_result());
}
let checks=0;
function both(source,want){assert.equal(execute(source,false),want,source);assert.equal(execute(source,true),want,source);checks+=2;}
function session(state,event,identity,consent,grant,revoked){
 const isNew=Number(state===0),isActive=Number(state===1);
 const startEvent=Number(event===0),continueEvent=Number(event===1),closeEvent=Number(event===2),revokeEvent=Number(event===3);
 const notRevoked=1-revoked;
 return `fn main(){let a=${identity}*${consent};let b=a*${grant};let c=b*${notRevoked};let d=${isNew}*${startEvent};let e=d*c;let f=${isActive}*${continueEvent};let g=f*c;let h=${isActive}*${closeEvent};let i=h*${identity};let j=i*${grant};let k=${isNew}*${revokeEvent};let l=${isActive}*${revokeEvent};let m=k+l;let n=m*${identity};let o=n*${grant};return o?3:j?2:e+g?1:-1;}`;
}
function route(local,cloud,permitted){
 return `fn main(){let a=${permitted}*${local};let b=${permitted}*${cloud};return a?1:b?2:0;}`;
}
function context(requested,budget,available,consent,grant){
 return `fn main(){let a=${requested}<${budget}?${requested}:${budget};let b=a<${available}?a:${available};let c=${consent}*${grant};return c*b;}`;
}
function tool(enabled,grant,consent){
 return `fn main(){let a=${enabled}*${grant};return a*${consent};}`;
}
for(const [s,e,i,c,g,r,want] of [
 [0,0,1,1,1,0,1],[1,1,1,1,1,0,1],[1,2,1,0,1,0,2],
 [0,3,1,0,1,0,3],[1,3,1,1,1,0,3],[0,0,0,1,1,0,-1],
 [0,0,1,0,1,0,-1],[0,0,1,1,0,0,-1],[0,0,1,1,1,1,-1],
 [2,1,1,1,1,0,-1],[3,1,1,1,1,0,-1],[1,1,1,0,1,0,-1]
]) both(session(s,e,i,c,g,r),want);
for(let i=0;i<=1;i++) for(let c=0;c<=1;c++) for(let g=0;g<=1;g++) for(let r=0;r<=1;r++)
 both(session(0,0,i,c,g,r),i*c*g*(1-r)?1:-1);
for(let local=0;local<=1;local++) for(let cloud=0;cloud<=1;cloud++) for(let permitted=0;permitted<=1;permitted++)
 both(route(local,cloud,permitted),permitted?(local?1:(cloud?2:0)):0);
for(const [r,b,a,c,g,want] of [
 [1024,512,256,1,1,256],[1024,2048,4096,1,1,1024],[4096,2048,1024,1,1,1024],
 [8192,8192,8192,1,1,8192],[100,100,100,0,1,0],[100,100,100,1,0,0],
 [0,100,100,1,1,0]
]) both(context(r,b,a,c,g),want);
for(let enabled=0;enabled<=1;enabled++) for(let grant=0;grant<=1;grant++) for(let consent=0;consent<=1;consent++)
 both(tool(enabled,grant,consent),enabled*grant*consent);
console.log('MIRA_RUNTIME_CORE_ASSERTIONS',checks,'PASS');
