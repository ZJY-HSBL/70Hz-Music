// LRC 一行可以包含多个时间戳。忽略元数据和无法定位的文本。
export function parseLyrics (source = '') {
  const entries = []
  const pattern = /\[(\d+):([0-5]\d(?:\.\d+)?)\]/g
  for (const line of (source || '').split(/\r?\n/)) {
    const text = line.replace(pattern, '').trim()
    if (!text) continue
    for (const [, minutes, seconds] of line.matchAll(pattern)) {
      entries.push({ time: Number(minutes) * 60 + Number(seconds), text })
    }
  }
  return entries.sort((a, b) => a.time - b.time)
}

export function currentLine (lines, time) {
  let left = 0
  let right = lines.length
  while (left < right) {
    const middle = Math.floor((left + right) / 2)
    if (lines[middle].time <= time) left = middle + 1
    else right = middle
  }
  return left - 1
}
