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

let changed = 0
for (const file of walk(path.join(process.cwd(), 'src'))) {
  let content = fs.readFileSync(file, 'utf8')
  const original = content
  content = content.replace(/ \/ :formatter="formatDateTimeCell">/g, ' :formatter="formatDateTimeCell" />')
  if (content !== original) {
    fs.writeFileSync(file, content)
    changed += 1
    console.log('fixed', path.relative(process.cwd(), file))
  }
}
console.log(`done, ${changed} files fixed`)
