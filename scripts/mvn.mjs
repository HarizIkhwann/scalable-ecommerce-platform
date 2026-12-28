// Runs the Maven wrapper with a local JDK 21+, or inside a Maven container when there is none.
import { spawnSync } from 'node:child_process';
import { resolve } from 'node:path';

const args = ['-B', '-ntp', ...process.argv.slice(2)];
const root = resolve(import.meta.dirname, '..');

function javacMajor() {
  const result = spawnSync('javac', ['-version'], { encoding: 'utf8' });
  return Number(/javac (\d+)/.exec(result.stdout ?? '')?.[1] ?? 0);
}

function run(command, commandArgs, options = {}) {
  const result = spawnSync(command, commandArgs, { stdio: 'inherit', cwd: root, ...options });
  process.exit(result.status ?? 1);
}

if (javacMajor() >= 21) {
  if (process.platform === 'win32') run('cmd', ['/c', 'mvnw.cmd', ...args]);
  else run('./mvnw', args);
} else {
  console.log('No JDK 21 found, running Maven in Docker.');
  run('docker', [
    'run', '--rm',
    '-v', `${root}:/workspace`,
    '-v', 'shop-m2:/root/.m2',
    // Lets Testcontainers start its databases next to this container.
    '-v', '/var/run/docker.sock:/var/run/docker.sock',
    '-e', 'TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal',
    '--add-host', 'host.docker.internal:host-gateway',
    '-w', '/workspace',
    'maven:3.9-eclipse-temurin-21',
    'mvn', ...args,
  ]);
}
