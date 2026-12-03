import { regionData } from 'element-china-area-data';

const toPickerNode = node => ({
	text: node.label,
	value: node.value,
	children: node.children?.length ? node.children.map(toPickerNode) : undefined
});

export const regionLocalData = regionData.map(toPickerNode);

const normalizeName = name => (name || '').trim();

const isMunicipalityCity = (province, city) => {
	const p = normalizeName(province);
	const c = normalizeName(city);
	return !c || c === p || c === '市辖区' || c === '县';
};

export const normalizeRegionNames = (province, city, district) => {
	const p = normalizeName(province);
	const d = normalizeName(district);
	let c = normalizeName(city);
	if (isMunicipalityCity(p, c)) {
		c = p;
	}
	return { province: p, city: c, district: d };
};

export const formatRegionText = (province, city, district) => {
	const { province: p, city: c, district: d } = normalizeRegionNames(province, city, district);
	return [p, c === p ? '' : c, d].filter(Boolean).join(' ');
};

export const findRegionModelValue = (province, city, district) => {
	const p = normalizeName(province);
	const c = normalizeName(city);
	const d = normalizeName(district);
	if (!p || !d) return '';

	const provinceNode = regionLocalData.find(item => item.text === p);
	if (!provinceNode?.children?.length) return '';

	const cityNodes = provinceNode.children;
	const tryMatchDistrict = nodes => {
		for (const cityNode of nodes) {
			const districtNode = (cityNode.children || []).find(item => item.text === d);
			if (districtNode) return districtNode.value;
		}
		return '';
	};

	if (isMunicipalityCity(p, c)) {
		return tryMatchDistrict(cityNodes);
	}

	const cityNode = cityNodes.find(item => item.text === c);
	if (!cityNode) return tryMatchDistrict(cityNodes);

	const districtNode = (cityNode.children || []).find(item => item.text === d);
	return districtNode?.value || '';
};

export const buildRegionColumns = (provinceIndex = 0, cityIndex = 0) => {
	const provinces = regionLocalData;
	const province = provinces[provinceIndex] || provinces[0] || { children: [] };
	const cities = province.children || [];
	const city = cities[cityIndex] || cities[0] || { children: [] };
	const districts = city.children || [];
	return [provinces, cities, districts];
};

export const findRegionIndices = (province, city, district) => {
	const { province: p, city: c, district: d } = normalizeRegionNames(province, city, district);
	if (!p) {
		return [0, 0, 0];
	}

	let provinceIndex = regionLocalData.findIndex(item => item.text === p);
	if (provinceIndex < 0) {
		provinceIndex = 0;
	}

	const cities = regionLocalData[provinceIndex]?.children || [];
	let cityIndex = cities.findIndex(item => item.text === c);
	if (cityIndex < 0) {
		cityIndex = 0;
	}

	const districts = cities[cityIndex]?.children || [];
	let districtIndex = districts.findIndex(item => item.text === d);
	if (districtIndex < 0) {
		districtIndex = 0;
	}

	return [provinceIndex, cityIndex, districtIndex];
};

export const parseRegionChange = detail => {
	const items = detail?.value || [];
	return normalizeRegionNames(
		items[0]?.text || '',
		items[1]?.text || '',
		items[2]?.text || ''
	);
};
