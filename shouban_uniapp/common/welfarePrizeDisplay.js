/** 福利赏屋赏品展示：完全相同（名称+图片）合并为一项并计数 */
export const welfarePrizeGroupKey = item => {
	const name = (item?.name || item?.prizeName || '').trim();
	const imageUrl = (item?.imageUrl || '').trim();
	return `${name}\0${imageUrl}`;
};

export const groupIdenticalPrizeItems = (list = []) => {
	const map = new Map();
	list.forEach(item => {
		const key = welfarePrizeGroupKey(item);
		const existing = map.get(key);
		if (!existing) {
			map.set(key, {
				...item,
				ids: item.id != null ? [item.id] : [],
				count: 1
			});
			return;
		}
		if (item.id != null) {
			existing.ids.push(item.id);
		}
		existing.count += 1;
	});
	return Array.from(map.values());
};
