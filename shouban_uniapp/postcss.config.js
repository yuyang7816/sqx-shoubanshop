import path from 'path';
import { fileURLToPath } from 'url';
import postcssMpLocalBg from './scripts/postcss-mp-local-bg.js';

const rootDir = path.dirname(fileURLToPath(import.meta.url));

export default {
	plugins: [
		postcssMpLocalBg({ root: rootDir }),
	],
};
