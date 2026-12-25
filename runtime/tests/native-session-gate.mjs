import fs from 'node:fs';
import assert from 'node:assert/strict';
const wasmPath=process.argv[2];
if(!wasmPath) throw new Error('usage: node runtime/tests/native-session-gate.mjs path/to/hsll-private-rc.wasm');
const bytes=fs.readFileSync(wasmPath);
assert(WebAssembly.validate(bytes));
const module=new WebAssembly.Module(bytes);
assert.deepEqual(WebAssembly.Module.imports(module),[]);
const expected=['compile_source','compile_source_folded','run','get_result','source_reset','source_push'];
assert.deepEqual(WebAssembly.Module.exports(module).map(x=>x.name).sort(),expected.sort());
function execute(identity,consent,grant,revoked,folded=false){
 for(const v of [identity,consent,grant,revoked]) assert(v===0||v===1,'canonical booleans only');
 const notRevoked=1-revoked;
 const source=`fn main(){let a=${identity};let b=${consent};let c=${grant};let d=${notRevoked};let e=a*b;let f=e*c;let g=f*d;return g;}`;
 const e=new WebAssembly.Instance(module).exports;
 assert.equal(e.source_reset(),1);
 for(const byte of Buffer.from(source,'ascii')) assert.equal(e.source_push(byte),1);
 assert((folded?e.compile_source_folded():e.compile_source())>0,`compile failed: ${source}`);
 assert.equal(e.run(),1);
 return Number(e.get_result());
}
let checks=0;
for(let i=0;i<=1;i++) for(let c=0;c<=1;c++) for(let g=0;g<=1;g++) for(let r=0;r<=1;r++){
 const expectedResult=i*c*g*(1-r);
 assert.equal(execute(i,c,g,r,false),expectedResult);
 assert.equal(execute(i,c,g,r,true),expectedResult);
 checks+=2;
}
assert.throws(()=>execute(2,1,1,0),/canonical booleans only/);
assert.throws(()=>execute(1,-1,1,0),/canonical booleans only/);
console.log('MIRA_NATIVE_SESSION_GATE',checks,'PASS');
