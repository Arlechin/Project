import * as THREE from "https://esm.sh/three@0.171.0";
import { OrbitControls } from "https://esm.sh/three@0.171.0/examples/jsm/controls/OrbitControls.js";

const canvas = document.querySelector("#track-showcase");

if (canvas) {
  const scene = new THREE.Scene();
  scene.background = new THREE.Color("#090909");

  const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 1.8));
  renderer.setSize(canvas.clientWidth, canvas.clientHeight, false);
  renderer.toneMapping = THREE.ACESFilmicToneMapping;

  const camera = new THREE.PerspectiveCamera(36, canvas.clientWidth / canvas.clientHeight, 0.1, 100);
  camera.position.set(0, 8.4, 8.4);

  const controls = new OrbitControls(camera, canvas);
  controls.enableDamping = true;
  controls.minDistance = 4;
  controls.maxDistance = 12;
  controls.maxPolarAngle = Math.PI * 0.48;
  controls.target.set(0, 0, 0);

  scene.add(new THREE.HemisphereLight("#ffffff", "#180000", 1.35));
  const key = new THREE.DirectionalLight("#ffffff", 3.2);
  key.position.set(3, 6, 4);
  scene.add(key);
  const red = new THREE.PointLight("#e10600", 9, 14);
  red.position.set(-3, 2, 2);
  scene.add(red);

  const ground = new THREE.Mesh(new THREE.CircleGeometry(7.6, 128), new THREE.MeshPhysicalMaterial({ color: "#101010", metalness: .45, roughness: .2, clearcoat: .45 }));
  ground.rotation.x = -Math.PI / 2;
  ground.position.y = -.08;
  scene.add(ground);

  const points = [
    [-2.9, 0, -1.2], [-1.9, 0, -2.45], [.6, 0, -2.6], [2.65, 0, -1.65],
    [2.9, 0, .1], [1.55, 0, 1.0], [2.15, 0, 2.4], [.15, 0, 2.85],
    [-2.25, 0, 1.95], [-2.95, 0, .25], [-1.35, 0, -.15], [-2.9, 0, -1.2]
  ].map(([x, y, z]) => new THREE.Vector3(x, y, z));

  const curve = new THREE.CatmullRomCurve3(points, true, "catmullrom", .35);
  const trackGeo = new THREE.TubeGeometry(curve, 260, .28, 16, true);
  const trackMat = new THREE.MeshStandardMaterial({ color: "#303030", metalness: .58, roughness: .2 });
  const track = new THREE.Mesh(trackGeo, trackMat);
  scene.add(track);

  const lineGeo = new THREE.TubeGeometry(curve, 260, .035, 8, true);
  const lineMat = new THREE.MeshStandardMaterial({ color: "#ffffff", emissive: "#541010", roughness: .24 });
  const line = new THREE.Mesh(lineGeo, lineMat);
  line.position.y = .05;
  scene.add(line);

  const pitCurve = new THREE.CatmullRomCurve3([
    new THREE.Vector3(-2.7, .08, -.95),
    new THREE.Vector3(-1.75, .08, -.55),
    new THREE.Vector3(-.65, .08, -.35),
    new THREE.Vector3(.35, .08, -.2)
  ]);
  scene.add(new THREE.Mesh(new THREE.TubeGeometry(pitCurve, 80, .075, 8, false), new THREE.MeshStandardMaterial({ color: "#e10600", emissive: "#250000" })));

  const kerbMat = new THREE.MeshStandardMaterial({ color: "#e10600", emissive: "#210000", roughness: .38 });
  for (let i = 0; i < 34; i++) {
    const t = i / 20;
    const p = curve.getPoint(t);
    const kerb = new THREE.Mesh(new THREE.BoxGeometry(.18, .06, .52), kerbMat);
    kerb.position.set(p.x, .12, p.z);
    kerb.rotation.y = t * Math.PI * 8;
    scene.add(kerb);
  }

  const markerMat = new THREE.MeshStandardMaterial({ color: "#d8c8a7", emissive: "#2b210d", metalness: .6, roughness: .18 });
  [0, 1, 2].forEach((_, index) => {
    const p = curve.getPoint(index / 3);
    const marker = new THREE.Mesh(new THREE.CylinderGeometry(.16, .16, .4, 24), markerMat);
    marker.position.set(p.x, .28, p.z);
    scene.add(marker);
  });

  const wallMat = new THREE.MeshStandardMaterial({ color: "#f7f7f7", roughness: .45 });
  const redMat = new THREE.MeshStandardMaterial({ color: "#e10600", emissive: "#230000", roughness: .36 });
  for (let i = 0; i < 11; i++) {
    const box = new THREE.Mesh(new THREE.BoxGeometry(.38, .18, .16), i % 2 ? wallMat : redMat);
    box.position.set(-2.7 + i * .5, .22, -3.12);
    scene.add(box);
  }

  const standMat = new THREE.MeshStandardMaterial({ color: "#bfc5cc", metalness: .45, roughness: .35 });
  for (let i = 0; i < 3; i++) {
    const stand = new THREE.Mesh(new THREE.BoxGeometry(1.3, .45, .24), standMat);
    stand.position.set(-3 + i * 1.45, .35, 3.55);
    stand.rotation.x = -.18;
    scene.add(stand);
  }

  const garageMat = new THREE.MeshStandardMaterial({ color: "#161616", metalness: .35, roughness: .3 });
  for (let i = 0; i < 8; i++) {
    const garage = new THREE.Mesh(new THREE.BoxGeometry(.42, .34, .45), garageMat);
    garage.position.set(-2.1 + i * .48, .26, -.82);
    scene.add(garage);
  }

  function addCar(t, color) {
    const p = curve.getPoint(t);
    const tangent = curve.getTangent(t);
    const car = new THREE.Group();
    const mat = new THREE.MeshStandardMaterial({ color, metalness: .75, roughness: .18 });
    const body = new THREE.Mesh(new THREE.BoxGeometry(.42, .11, .18), mat);
    const wing = new THREE.Mesh(new THREE.BoxGeometry(.52, .04, .24), mat);
    wing.position.z = -.18;
    car.add(body, wing);
    car.position.set(p.x, .34, p.z);
    car.rotation.y = Math.atan2(tangent.x, tangent.z);
    scene.add(car);
    return car;
  }
  const cars = [addCar(.08, "#e10600"), addCar(.42, "#ff8a00"), addCar(.72, "#1f7cff")];

  function resize() {
    const width = canvas.clientWidth;
    const height = canvas.clientHeight;
    renderer.setSize(width, height, false);
    camera.aspect = width / height;
    camera.updateProjectionMatrix();
  }

  function animate() {
    track.rotation.y += .002;
    line.rotation.y = track.rotation.y;
    cars.forEach((car, index) => {
      car.rotation.y += 0;
      car.position.y = .34 + Math.sin(performance.now() * .002 + index) * .015;
    });
    controls.update();
    renderer.render(scene, camera);
    requestAnimationFrame(animate);
  }

  window.addEventListener("resize", resize);
  resize();
  animate();
}
