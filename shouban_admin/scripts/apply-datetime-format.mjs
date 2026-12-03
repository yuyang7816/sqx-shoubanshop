import fs from 'fs'
import path from 'path'

function walk(dir, files = []) {
  for (const name of fs.readdirSync(dir)) {
    const fullPath = path.join(dir, name)
    const stat = fs.statSync(fullPath)
    if (stat.isDirectory()) walk(fullPath, files)
    else if (fullPath.endsWith('.vue')) files.push(fullPath)
  }
  return files
}

function ensureToolImport(content) {
  const needsDateTime = content.includes('formatDateTime(')
  const needsCell = content.includes('formatDateTimeCell')
  if (!needsDateTime && !needsCell) return content

  const importMatch = content.match(/import\s*\{([^}]*)\}\s*from '@\/utils\/tool'/)
  if (importMatch) {
    const parts = importMatch[1]
      .split(',')
      .map((item) => item.trim())
      .filter(Boolean)
    if (needsDateTime && !parts.includes('formatDateTime')) parts.push('formatDateTime')
    if (needsCell && !parts.includes('formatDateTimeCell')) parts.push('formatDateTimeCell')
    return content.replace(importMatch[0], `import { ${parts.join(', ')} } from '@/utils/tool'`)
  }

  const imports = []
  if (needsDateTime) imports.push('formatDateTime')
  if (needsCell) imports.push('formatDateTimeCell')
  return content.replace('<script setup>', `<script setup>\nimport { ${imports.join(', ')} } from '@/utils/tool'`)
}

const files = walk(path.join(process.cwd(), 'src'))
let changed = 0

for (const file of files) {
  let content = fs.readFileSync(file, 'utf8')
  const original = content

  content = content.replace(
    /<el-table-column((?:(?!>).)*\bprop="[^"]*Time[^"]*")(?:(?!>).)*>/g,
    (match, attrsPart) => {
      if (/\bformatter=/.test(match)) return match
      return match.replace(/>$/, ' :formatter="formatDateTimeCell">')
    },
  )

  content = content.replace(
    /\{\{\s*([a-zA-Z0-9_.?[\]'"]+?(?:Time|Date))\s*\|\|\s*'-'\s*\}\}/g,
    '{{ formatDateTime($1) }}',
  )

  if (content !== original) {
    content = ensureToolImport(content)
    fs.writeFileSync(file, content)
    changed += 1
    console.log('updated', path.relative(process.cwd(), file))
  }
}

console.log(`done, ${changed} files updated`)
