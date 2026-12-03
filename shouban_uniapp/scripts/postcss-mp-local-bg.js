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
const BG_PROPS = new Set(['background', 'background-image']);

const stripQuotes = value => value.trim().replace(/^['"]|['"]$/g, '');

const resolveAssetPath = (rawPath, sourceFile, projectRoot) => {
	const assetPath = stripQuotes(rawPath);
	if (!assetPath || /^https?:\/\//i.test(assetPath) || assetPath.startsWith('data:')) {
		return null;
	}

	let candidate = null;
	if (assetPath.startsWith('/static/')) {
		candidate = path.join(projectRoot, 'static', assetPath.slice('/static/'.length));
	} else if (assetPath.startsWith('/my/static/')) {
		candidate = path.join(projectRoot, 'my/static', assetPath.slice('/my/static/'.length));
	} else if (assetPath.startsWith('/')) {
		candidate = path.join(projectRoot, assetPath.slice(1));
	} else if (sourceFile && !sourceFile.includes('node_modules')) {
		candidate = path.resolve(path.dirname(sourceFile), assetPath);
	}

	if (!candidate) {
		return null;
	}
	if (fs.existsSync(candidate)) {
		return candidate;
	}

	const normalized = assetPath.replace(/\\/g, '/');
	const staticMatch = normalized.match(/(?:^|\/)static\/(.+)$/);
	if (staticMatch) {
		const fallback = path.join(projectRoot, 'static', staticMatch[1]);
		if (fs.existsSync(fallback)) {
			return fallback;
		}
	}
	const myStaticMatch = normalized.match(/(?:^|\/)my\/static\/(.+)$/);
	if (myStaticMatch) {
		const fallback = path.join(projectRoot, 'my/static', myStaticMatch[1]);
		if (fs.existsSync(fallback)) {
			return fallback;
		}
	}
	return candidate;
};

const toDataUri = filePath => {
	if (!filePath || !fs.existsSync(filePath)) {
		return null;
	}
	const ext = path.extname(filePath).toLowerCase();
	const mime = MIME_MAP[ext] || 'application/octet-stream';
	const base64 = fs.readFileSync(filePath).toString('base64');
	return `url("data:${mime};base64,${base64}")`;
};

const replaceLocalUrls = (value, sourceFile, projectRoot) => {
	if (!value || !value.includes('url(')) {
		return value;
	}
	return value.replace(URL_PATTERN, (match, raw) => {
		const filePath = resolveAssetPath(raw, sourceFile, projectRoot);
		if (!filePath) {
			return match;
		}
		const dataUri = toDataUri(filePath);
		return dataUri || match;
	});
};

export default function postcssMpLocalBg(options = {}) {
	const projectRoot = options.root || process.cwd();
	const enabled = options.enabled !== false && process.env.UNI_PLATFORM === 'mp-weixin';

	return {
		postcssPlugin: 'postcss-mp-local-bg',
		Declaration(decl) {
			if (!enabled || !BG_PROPS.has(decl.prop)) {
				return;
			}
			const sourceFile = decl.source?.input?.from;
			const nextValue = replaceLocalUrls(decl.value, sourceFile, projectRoot);
			if (nextValue !== decl.value) {
				decl.value = nextValue;
			}
		}
	};
}

postcssMpLocalBg.postcss = true;
