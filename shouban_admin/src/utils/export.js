/**
 * 将表格数据导出为 CSV（Excel 可直接打开）
 */
export function exportCsv(filename, columns, rows) {
  const header = columns.map((col) => col.label).join(',')
  const lines = rows.map((row) =>
    columns
      .map((col) => {
        const raw = typeof col.formatter === 'function' ? col.formatter(row) : row[col.prop]
        const text = raw == null ? '' : String(raw)
        return `"${text.replace(/"/g, '""')}"`
      })
      .join(','),
  )
  const blob = new Blob(['\uFEFF' + [header, ...lines].join('\n')], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename.endsWith('.csv') ? filename : `${filename}.csv`
  link.click()
  URL.revokeObjectURL(link.href)
}
