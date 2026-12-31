export const Mode = Object.freeze({ ORDER: 0, REPEAT: 1, RANDOM: 2, LOOP: 3, FAVORITES: 4 })

// -1 表示队列已结束。手动切歌时跳过单曲重复规则。
export function nextIndex ({ current, size, mode, direction = 1, ended = false }, random = Math.random) {
  if (!size) return -1
  if (current < 0 || current >= size) return direction < 0 ? size - 1 : 0
  if (mode === Mode.REPEAT && ended) return current
  if (mode === Mode.RANDOM) {
    if (size === 1) return 0
    const offset = 1 + Math.floor(random() * (size - 1))
    return (current + offset) % size
  }
  const next = current + direction
  if (mode === Mode.ORDER && (next < 0 || next >= size)) return -1
  return (next + size) % size
}

export function formatTime (seconds) {
  if (!Number.isFinite(seconds) || seconds < 0) return '00:00'
  return [Math.floor(seconds / 60), Math.floor(seconds % 60)]
    .map(part => String(part).padStart(2, '0')).join(':')
}
