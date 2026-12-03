import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { processMpWxssBackgrounds } from './vite-mp-local-bg.js';

const rootDir = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const OUTPUT_CANDIDATES = [
	'dist/dev/mp-weixin',
	'dist/build/mp-weixin',
	'unpackage/dist/dev/mp-weixin',
	'unpackage/dist/build/mp-weixin',
];

const dirs = OUTPUT_CANDIDATES
	.map(rel => path.join(rootDir, rel))
	.filter(dir => fs.existsSync(dir));

if (!dirs.length) {
	console.log('[mp-local-bg] 未找到小程序输出目录，跳过');
	process.exit(0);
}

dirs.forEach(dir => {
	processMpWxssBackgrounds(dir, rootDir);
	console.log(`[mp-local-bg] 已处理 ${dir}`);
});
