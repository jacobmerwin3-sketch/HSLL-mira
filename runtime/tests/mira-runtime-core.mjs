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
function admission(identity,consent,grant,revoked,stateFlag,eventFlag,code){
 const nr=1-revoked;
 return `fn main(){let a=${identity};let b=${consent};let c=${grant};let d=${nr};let e=${stateFlag};let f=${eventFlag};let g=a*b;let h=g*c;let i=h*d;let j=i*e;let k=j*f;return k*${code};}`;
}
function closeOrRevoke(identity,grant,stateFlag,eventFlag,code){
 return `fn main(){let a=${identity};let b=${grant};let c=${stateFlag};let d=${eventFlag};let e=a*b;let f=e*c;let g=f*d;return g*${code};`;
}
function session(state,event,identity,consent,grant,revoked){
 if(state===0&&event===0) return admission(identity,consent,grant,revoked,1,1,1);
 if(state===1&&event===1) return admission(identity,consent,grant,revoked,1,1,1);
 if(state===1&&event===2) return closeOrRevoke(identity,grant,1,1,2);
 if((state===0||state===1)&&event===3) return closeOrRevoke(identity,grant,1,1,3);
 return 'fn main(){return 0*0;}';
}
function route(local,cloud,permitted){
 return `fn main(){let a=${permitted};let b=${local};let c=a*b;let d=${permitted};let e=${cloud};let f=d*e;return c?1:f?2:0;}`;
}
function context(requested,budget,available,consent,grant){
 return `fn main(){let a=${requested}<${budget}?${requested}:${budget};let b=a<${available}?a:${available};let c=${consent};let d=${grant};let e=c*d;return e*b;}`;
}
function tool(enabled,grant,consent){
 return `fn main(){let a=${enabled};let b=${grant};let c=${consent};let d=a*b;let e=d*c;return e;}`;
}
for(const [s,e,i,c,g,r,want] of [
 [0,0,1,1,1,0,1],[1,1,1,1,1,0,1],[1,2,1,0,1,0,2],
 [0,3,1,0,1,0,3],[1,3,1,1,1,0,3],[0,0,0,1,1,0,-1],
 [0,0,1,0,1,0,-1],[0,0,1,1,0,0,-1],[0,0,1,1,1,1,-1],
 [2,1,1,1,1,0,-1],[3,1,1,1,1,0,-1],[1,1,1,0,1,0,-1]
]) both(session(s,e,i,c,g,r),want<0?0:want);
for(let i=0;i<=1;i++) for(let c=0;c<=1;c++) for(let g=0;g<=1;g++) for(let r=0;r<=1;r++)
 both(session(0,0,i,c,g,r),i*c*g*(1-r));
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
