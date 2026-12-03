import path from 'path';
import { fileURLToPath } from 'url';
import { patchWxssInDir } from './mp-wxss-bg-utils.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const projectRoot = path.resolve(__dirname, '..');

const targets = [
	path.join(projectRoot, 'dist/build/mp-weixin'),
	path.join(projectRoot, 'dist/dev/mp-weixin')
];

let total = 0;
targets.forEach(dir => {
	const count = patchWxssInDir(dir, projectRoot);
	if (count > 0) {
		console.log(`[patch-mp-wxss-bg] ${dir}: ${count} file(s)`);
		total += count;
	}
});

if (total === 0) {
	console.log('[patch-mp-wxss-bg] no wxss files needed patching');
}
