import path from 'path';
import { patchWxssInDir } from './mp-wxss-bg-utils.js';

export default function viteMpInlineBg(options = {}) {
	let outDir = '';
	const projectRoot = options.root || process.cwd();
	const enabled = () => process.env.UNI_PLATFORM === 'mp-weixin';

	const runPatch = dir => {
		if (!enabled() || !dir) {
			return;
		}
		const patched = patchWxssInDir(dir, projectRoot);
		if (patched > 0) {
			console.log(`[vite-mp-inline-bg] inlined local background images in ${patched} wxss file(s)`);
		}
	};

	return {
		name: 'vite-mp-inline-bg',
		apply: 'build',
		enforce: 'post',
		configResolved(config) {
			outDir = path.resolve(config.root, config.build.outDir);
		},
		writeBundle(options) {
			runPatch(options.dir || outDir);
		},
		buildEnd() {
			setTimeout(() => runPatch(outDir), 0);
		}
	};
}
