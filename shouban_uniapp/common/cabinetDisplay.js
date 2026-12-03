/** 赏袋/魔王柜展示：完全相同赏品（名称+图片+现货/预售）合并为一项并计数 */
export const cabinetItemGroupKey = item => {
	const name = (item?.name || '').trim();
	const imageUrl = (item?.imageUrl || '').trim();
	const type = item?.type || (item?.goodsType === 2 ? '预售' : '现货');
	return `${name}\0${imageUrl}\0${type}`;
};

export const groupIdenticalCabinetItems = (list = []) => {
	const map = new Map();
	list.forEach(item => {
		const key = cabinetItemGroupKey(item);
		const existing = map.get(key);
		if (!existing) {
			map.set(key, {
				...item,
				ids: [item.id],
				count: 1
			});
			return;
		}
		existing.ids.push(item.id);
		existing.count += 1;
		if (item.delivered != null) {
			existing.delivered = !!existing.delivered && !!item.delivered;
		}
	});
	return Array.from(map.values());
};

export const isCabinetGroupSelected = (group, selectedIds) =>
	(group?.ids || []).every(id => selectedIds.includes(id));

export const toggleCabinetGroupSelection = (group, selectedIds) => {
	const ids = group?.ids || [];
	const allSelected = ids.length > 0 && ids.every(id => selectedIds.includes(id));
	if (allSelected) {
		return selectedIds.filter(id => !ids.includes(id));
	}
	const next = [...selectedIds];
	ids.forEach(id => {
		if (!next.includes(id)) {
			next.push(id);
		}
	});
	return next;
};
