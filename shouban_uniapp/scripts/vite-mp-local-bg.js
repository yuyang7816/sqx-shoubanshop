import fs from 'fs';
import path from 'path';

const MIME_MAP = {
	'.png': 'image/png',
	'.jpg': 'image/jpeg',
	'.jpeg': 'image/jpeg',
	'.gif': 'image/gif',
	'.webp': 'image/webp',
	'.svg': 'image/svg+xml'
};

const URL_PATTERN = /url\(([^)]+)\)/g;
const SEARCH_DIRS = ['static/image', 'static/image/my', 'static/image/index', 'my/static'];

const stripQuotes = value => value.trim().replace(/^['"]|['"]$/g, '');

const toDataUriFromFile = filePath => {
	if (!filePath || !fs.existsSync(filePath)) {
		return null;
	}
	const ext = path.extname(filePath).toLowerCase();
	const mime = MIME_MAP[ext] || 'application/octet-stream';
	const base64 = fs.readFileSync(filePath).toString('base64');
	return `url("data:${mime};base64,${base64}")`;
};

const findSourceAsset = (assetPath, projectRoot) => {
	const normalized = assetPath.replace(/\\/g, '/');
	if (normalized.startsWith('/static/')) {
		const candidate = path.join(projectRoot, 'static', normalized.slice('/static/'.length));
		if (fs.existsSync(candidate)) {
			return candidate;
		}
	}
	if (normalized.startsWith('/my/static/')) {
		const candidate = path.join(projectRoot, 'my/static', normalized.slice('/my/static/'.length));
		if (fs.existsSync(candidate)) {
			return candidate;
		}
	}

	const fileName = path.posix.basename(normalized);
	const plainName = fileName.replace(/\.([a-f0-9]{8})(\.[^./]+)$/i, '$2');
	if (plainName !== fileName) {
		const stem = path.posix.basename(plainName, path.posix.extname(plainName));
		const ext = path.posix.extname(plainName).slice(1);
		for (const dir of SEARCH_DIRS) {
			const candidate = path.join(projectRoot, dir, `${stem}.${ext}`);
			if (fs.existsSync(candidate)) {
				return candidate;
			}
		}
	}

	const staticMatch = normalized.match(/(?:^|\/)static\/(.+)$/);
	if (staticMatch) {
		const candidate = path.join(projectRoot, 'static', staticMatch[1]);
		if (fs.existsSync(candidate)) {
			return candidate;
		}
	}
	const myStaticMatch = normalized.match(/(?:^|\/)my\/static\/(.+)$/);
	if (myStaticMatch) {
		const candidate = path.join(projectRoot, 'my/static', myStaticMatch[1]);
		if (fs.existsSync(candidate)) {
			return candidate;
		}
	}
	return null;
};

const resolveDiskAsset = (rawPath, wxssFile, projectRoot) => {
	const assetPath = stripQuotes(rawPath);
	if (!assetPath || /^https?:\/\//i.test(assetPath) || assetPath.startsWith('data:')) {
		return null;
	}

	const relativeCandidate = path.resolve(path.dirname(wxssFile), assetPath);
	if (fs.existsSync(relativeCandidate)) {
		return relativeCandidate;
	}
	return findSourceAsset(assetPath, projectRoot);
};

const inlineLocalBackgroundUrls = (cssText, wxssFile, projectRoot) => cssText.replace(URL_PATTERN, (match, raw) => {
	const filePath = resolveDiskAsset(raw, wxssFile, projectRoot);
	if (!filePath) {
		return match;
	}
	const dataUri = toDataUriFromFile(filePath);
	return dataUri || match;
});

const walkWxssFiles = (dir, files = []) => {
	if (!fs.existsSync(dir)) {
		return files;
	}
	fs.readdirSync(dir, { withFileTypes: true }).forEach(entry => {
		const fullPath = path.join(dir, entry.name);
		if (entry.isDirectory()) {
			walkWxssFiles(fullPath, files);
		} else if (entry.name.endsWith('.wxss')) {
			files.push(fullPath);
		}
	});
	return files;
};

const MP_OUTPUT_CANDIDATES = [
	'dist/dev/mp-weixin',
	'dist/build/mp-weixin',
	'unpackage/dist/dev/mp-weixin',
	'unpackage/dist/build/mp-weixin',
];

const resolveMpOutputDirs = (projectRoot, preferred = '') => {
	const dirs = [];
	if (preferred && fs.existsSync(preferred)) {
		dirs.push(preferred);
	}
	MP_OUTPUT_CANDIDATES.forEach(rel => {
		const fullPath = path.resolve(projectRoot, rel);
		if (fs.existsSync(fullPath) && !dirs.includes(fullPath)) {
			dirs.push(fullPath);
		}
	});
	return dirs;
};

export const processMpWxssBackgrounds = (outputDir, projectRoot) => {
	walkWxssFiles(outputDir).forEach(wxssFile => {
		const source = fs.readFileSync(wxssFile, 'utf8');
		const next = inlineLocalBackgroundUrls(source, wxssFile, projectRoot);
		if (next !== source) {
			fs.writeFileSync(wxssFile, next, 'utf8');
		}
	});
};

/** 微信小程序 WXSS 不支持本地 background-image，构建完成后把 wxss 内本地 url 内联为 base64 */
export default function viteMpLocalBg(options = {}) {
	const enabled = options.enabled !== false;
	let outputDir = '';
	let projectRoot = '';

	const run = () => {
		if (!enabled || process.env.UNI_PLATFORM !== 'mp-weixin' || !projectRoot) {
			return;
		}
		resolveMpOutputDirs(projectRoot, outputDir).forEach(dir => {
			processMpWxssBackgrounds(dir, projectRoot);
		});
	};

	return {
		name: 'vite-mp-local-bg',
		enforce: 'post',
		configResolved(config) {
			projectRoot = options.root || config.root;
			outputDir = options.outputDir || path.resolve(projectRoot, config.build.outDir);
		},
		closeBundle: run,
		writeBundle: run,
		buildEnd: run,
	};
}
