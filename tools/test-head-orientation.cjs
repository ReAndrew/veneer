// Run with node tools/test-head-orientation.cjs using the panel's own Three.js build.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const web = path.resolve(__dirname, '../veneer-hacks/src/main/resources/web');
const THREE = require(path.join(web, 'three.min.js'));
const panel = fs.readFileSync(path.join(web, 'panel.js'), 'utf8');
const source = panel.match(/function orientHead\([\s\S]*?\n      \}/)[0];
const orientHead = vm.runInNewContext('(' + source + ')');
const camera = new THREE.PerspectiveCamera();
const node = {_cube: new THREE.Object3D(), _frame: new THREE.Object3D(), _hit: new THREE.Object3D()};
node._cube.rotation.set(2, 1, 0.8);
for (const xyz of [[50,30,75], [0,100,0.01], [0,0,-95], [0,0,95]]) {
  camera.position.set(...xyz);
  camera.lookAt(0,0,0);
  for (const yaw of [0, Math.PI/12, -Math.PI/12, 0]) {
    orientHead(node, camera, yaw);
    const q = camera.quaternion.clone().invert().multiply(node._cube.quaternion);
    assert.ok(new THREE.Vector3(0,1,0).applyQuaternion(q).y > 0.99999);
    assert.ok(new THREE.Vector3(0,0,1).applyQuaternion(q).z > 0.96);
    assert.ok(node._frame.quaternion.equals(node._cube.quaternion));
    assert.ok(node._hit.quaternion.equals(node._cube.quaternion));
  }
}
