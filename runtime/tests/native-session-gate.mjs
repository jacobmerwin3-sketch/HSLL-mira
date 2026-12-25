import fs from 'node:fs';
import assert from 'node:assert/strict';

const wasmPath = process.argv[2];
if (!wasmPath) {
  throw new Error('usage: node runtime/tests/native-session-gate.mjs path/to/hsll-private-rc.wasm');
}
const bytes = fs.readFileSync(wasmPath);
assert(WebAssembly.validate(bytes), 'canonical HSLL private-RC Wasm must validate');
const module = new WebAssembly.Module(bytes);
assert.deepEqual(WebAssembly.Module.imports(module), [], 'HSLL runtime kernel must have zero host imports');
const e = new WebAssembly.Instance(module).exports;
assert.deepEqual(
  Object.keys(e).sort(),
  ['compile_source','compile_source_folded','run','get_result','source_reset','source_push'].sort(),
  'unexpected compiler/runtime capability surface'
);

function execute(identity, consent, grant, revoked, folded = false) {
  for (const value of [identity, consent, grant, revoked]) {
    assert(value === 0 || value === 1, 'gate inputs must be canonical booleans');
  }
  const source = `fn main(){let a=${identity};let b=${consent};let c=${grant};let d=${revoked};return a*b*c*(1-d);}`;
  assert.equal(e.source_reset(), 1);
  for (const byte of Buffer.from(source, 'ascii')) assert.equal(e.source_push(byte), 1);
  const compiled = folded ? e.compile_source_folded() : e.compile_source();
  assert(compiled > 0, `HSLL compilation failed for ${source}`);
  assert.equal(e.run(), 1, 'valid gate program must execute');
  return Number(e.get_result());
}

let checks = 0;
for (let identity = 0; identity <= 1; identity++) {
  for (let consent = 0; consent <= 1; consent++) {
    for (let grant = 0; grant <= 1; grant++) {
      for (let revoked = 0; revoked <= 1; revoked++) {
        const expected = identity * consent * grant * (1 - revoked);
        assert.equal(execute(identity, consent, grant, revoked, false), expected);
        assert.equal(execute(identity, consent, grant, revoked, true), expected);
        checks += 2;
      }
    }
  }
}
assert.throws(() => execute(2, 1, 1, 0), /gate inputs must be canonical booleans/);
assert.throws(() => execute(1, -1, 1, 0), /gate inputs must be canonical booleans/);
console.log('MIRA_NATIVE_SESSION_GATE', checks, 'PASS');
