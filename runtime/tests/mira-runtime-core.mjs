import fs from 'node:fs';
import assert from 'node:assert/strict';

const wasmPath = process.argv[2];
if (!wasmPath) throw new Error('usage: node runtime/tests/mira-runtime-core.mjs path/to/hsll-private-rc.wasm');
const bytes = fs.readFileSync(wasmPath);
assert(WebAssembly.validate(bytes), 'canonical HSLL private-RC Wasm must validate');
const module = new WebAssembly.Module(bytes);
assert.deepEqual(WebAssembly.Module.imports(module), [], 'runtime kernel must have zero host imports');
const expectedExports = ['compile_source','compile_source_folded','run','get_result','source_reset','source_push'];
assert.deepEqual(WebAssembly.Module.exports(module).map(x=>x.name).sort(), expectedExports.sort());

function execute(source, folded=false) {
  const e = new WebAssembly.Instance(module).exports;
  assert.equal(e.source_reset(), 1);
  for (const byte of Buffer.from(source, 'ascii')) assert.equal(e.source_push(byte), 1);
  assert(e[folded ? 'compile_source_folded' : 'compile_source']() > 0, `compile failed: ${source}`);
  assert.equal(e.run(), 1, `execution failed: ${source}`);
  return Number(e.get_result());
}
function both(source, expected) {
  assert.equal(execute(source, false), expected, source);
  assert.equal(execute(source, true), expected, source);
  checks += 2;
}
function session(state,event,identity,consent,grant,revoked) {
  return `fn main(){let state=${state};let event=${event};let identity=${identity};let consent=${consent};let grant=${grant};let revoked=${revoked};let normal=(identity==1)*(consent==1)*(grant==1)*(revoked==0);let start=(state==0)*(event==0)*normal;let keep=(state==1)*(event==1)*normal;let close=(state==1)*(event==2)*(identity==1)*(grant==1);let revoke=((state==0)||(state==1))*(event==3)*(identity==1)*(grant==1);return (revoke?3:(close?2:((start||keep)?1:-1)));}`;
}
function route(modality,local,cloud,permitted) {
  return `fn main(){let modality=${modality};let local=${local};let cloud=${cloud};let permitted=${permitted};let valid=(modality>=0)*(modality<=3)*((local==0)||(local==1))*((cloud==0)||(cloud==1))*((permitted==0)||(permitted==1));let chosen=(local==1)*(permitted==1)?1:((cloud==1)*(permitted==1)?2:0);return valid?chosen:-1;}`;
}
function context(requested,budget,available,consent,grant) {
  return `fn main(){let requested=${requested};let budget=${budget};let available=${available};let consent=${consent};let grant=${grant};let valid=(requested>=0)*(requested<=8192)*(budget>=0)*(budget<=8192)*(available>=0)*(available<=8192)*((consent==0)||(consent==1))*((grant==0)||(grant==1));let cap=requested<budget?requested:budget;let bounded=cap<available?cap:available;return valid?(consent*grant*bounded):-1;}`;
}
function tool(toolId,enabled,grant,consent) {
  return `fn main(){let tool=${toolId};let enabled=${enabled};let grant=${grant};let consent=${consent};let valid=(tool>=0)*(tool<=15)*((enabled==0)||(enabled==1))*((grant==0)||(grant==1))*((consent==0)||(consent==1));return valid?(enabled*grant*consent):-1;}`;
}
let checks=0;

// Session state machine: valid starts/continues, explicit close, and revocation.
for (const [s,e,i,c,g,r,want] of [
  [0,0,1,1,1,0,1], [1,1,1,1,1,0,1], [1,2,1,0,1,0,2],
  [0,3,1,0,1,0,3], [1,3,1,1,1,0,3],
  [0,0,0,1,1,0,-1], [0,0,1,0,1,0,-1], [0,0,1,1,0,0,-1],
  [0,0,1,1,1,1,-1], [2,1,1,1,1,0,-1], [3,1,1,1,1,0,-1],
  [1,1,1,0,1,0,-1], [1,1,1,1,0,0,-1]
]) both(session(s,e,i,c,g,r),want);

// Exhaustive normal admission truth table.
for(let i=0;i<=1;i++) for(let c=0;c<=1;c++) for(let g=0;g<=1;g++) for(let r=0;r<=1;r++)
  both(session(0,0,i,c,g,r), i*c*g*(1-r) ? 1 : -1);

// Inference routing: local-first, then cloud; policy denial fails closed.
for(let modality=0;modality<=3;modality++) for(let local=0;local<=1;local++)
  for(let cloud=0;cloud<=1;cloud++) for(let permitted=0;permitted<=1;permitted++)
    both(route(modality,local,cloud,permitted), permitted ? (local ? 1 : (cloud ? 2 : 0)) : 0);

// Context assembly budget: never exceed request, policy budget, or available capacity.
for(const [r,b,a,c,g,want] of [
  [1024,512,256,1,1,256], [1024,2048,4096,1,1,1024],
  [4096,2048,1024,1,1,1024], [8192,8192,8192,1,1,8192],
  [100,100,100,0,1,0], [100,100,100,1,0,0],
  [-1,100,100,1,1,-1], [8193,100,100,1,1,-1],
  [100,-1,100,1,1,-1], [100,100,8193,1,1,-1]
]) both(context(r,b,a,c,g),want);

// Tool execution is denied unless all three independent gates are true.
for(let t=0;t<=15;t++) for(let enabled=0;enabled<=1;enabled++)
  for(let grant=0;grant<=1;grant++) for(let consent=0;consent<=1;consent++)
    both(tool(t,enabled,grant,consent),enabled*grant*consent);
both(tool(-1,1,1,1),-1);
both(tool(16,1,1,1),-1);

console.log('MIRA_RUNTIME_CORE_ASSERTIONS',checks,'PASS');
