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

const stripQuotes = value => value.trim().replace(/^['"]|['"]$/g, '');

const toDataUri = (buffer, filePath) => {
	const ext = path.extname(filePath).toLowerCase();
	const mime = MIME_MAP[ext] || 'application/octet-stream';
	const base64 = Buffer.from(buffer).toString('base64');
	return `url("data:${mime};base64,${base64}")`;
};

const walkFiles = (dir, matcher, result = []) => {
	if (!fs.existsSync(dir)) {
		return result;
	}
	fs.readdirSync(dir, {
		withFileTypes: true
	}).forEach(entry => {
		const fullPath = path.join(dir, entry.name);
		if (entry.isDirectory()) {
			walkFiles(fullPath, matcher, result);
			return;
		}
		if (matcher(fullPath)) {
			result.push(fullPath);
		}
	});
	return result;
};

const findSourceAsset = (url, projectRoot) => {
	const fileName = path.basename(url);
	const hashedMatch = fileName.match(/^(.+)\.[a-f0-9]{8}\.(png|jpe?g|gif|webp|svg)$/i);
	const candidates = hashedMatch ? [`${hashedMatch[1]}.${hashedMatch[2]}`, fileName] : [fileName];
	const searchRoots = [
		path.join(projectRoot, 'static'),
		path.join(projectRoot, 'my/static')
	];

	for (const root of searchRoots) {
		const files = walkFiles(root, fullPath => {
			const base = path.basename(fullPath);
			return candidates.some(name => name.toLowerCase() === base.toLowerCase());
		});
		if (files.length) {
			return files[0];
		}
	}
	return null;
};

export const resolveCssUrlPath = (url, cssDir, projectRoot) => {
	if (!url || url.startsWith('data:') || /^https?:\/\//i.test(url)) {
		return null;
	}
	const relativePath = path.resolve(cssDir, url);
	if (fs.existsSync(relativePath)) {
		return relativePath;
	}
	return findSourceAsset(url, projectRoot);
};

export const inlineCssBackgroundUrls = (css, cssFile, projectRoot) => {
	if (!css || !css.includes('url(')) {
		return css;
	}
	const cssDir = path.dirname(cssFile);
	return css.replace(/url\(([^)]+)\)/g, (match, raw) => {
		const url = stripQuotes(raw);
		const imgPath = resolveCssUrlPath(url, cssDir, projectRoot);
		if (!imgPath) {
			return match;
		}
		return toDataUri(fs.readFileSync(imgPath), imgPath);
	});
};

export const patchWxssFile = (wxssPath, projectRoot) => {
	const css = fs.readFileSync(wxssPath, 'utf8');
	const nextCss = inlineCssBackgroundUrls(css, wxssPath, projectRoot);
	if (nextCss === css) {
		return false;
	}
	fs.writeFileSync(wxssPath, nextCss, 'utf8');
	return true;
};

export const patchWxssInDir = (outDir, projectRoot) => {
	const wxssFiles = walkFiles(outDir, filePath => filePath.endsWith('.wxss'));
	let patched = 0;
	wxssFiles.forEach(file => {
		if (patchWxssFile(file, projectRoot)) {
			patched += 1;
		}
	});
	return patched;
};
