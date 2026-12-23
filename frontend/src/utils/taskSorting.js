export const getDueDateValue = (due) => {
  if (!due) return Number.MAX_SAFE_INTEGER

  if (/^\d{4}-\d{2}-\d{2}$/.test(due)) {
    const [year, month, day] = due.split('-').map(Number)
    return new Date(year, month - 1, day).getTime()
  }

  const parsed = new Date(due)
  if (!Number.isNaN(parsed.getTime())) return parsed.getTime()

  const currentYear = new Date().getFullYear()
  const parsedWithYear = new Date(`${due}, ${currentYear}`)

  return Number.isNaN(parsedWithYear.getTime())
    ? Number.MAX_SAFE_INTEGER
    : parsedWithYear.getTime()
}

const getCreatedAt = (task) => {
  if (typeof task.createdAt !== 'string') return null
  const timestamp = Date.parse(task.createdAt)
  return Number.isNaN(timestamp) ? null : timestamp
}

const getLegacyTaskOrdinal = (task) => {
  const match = /^task-(\d+)$/.exec(task.id)
  return match ? Number(match[1]) : null
}

export const sortTasks = (tasks, sortBy) => {
  const originalOrder = new Map(tasks.map((task, index) => [task.id, index]))

  return [...tasks].sort((a, b) => {
    if (sortBy === 'priority') {
      const priorityOrder = { High: 1, Medium: 2, Low: 3 }
      return (priorityOrder[a.priority] ?? 4) - (priorityOrder[b.priority] ?? 4)
    }

    if (sortBy === 'due') {
      return getDueDateValue(a.due) - getDueDateValue(b.due)
    }

    if (sortBy === 'newest') {
      const aCreatedAt = getCreatedAt(a)
      const bCreatedAt = getCreatedAt(b)

      if (aCreatedAt !== null && bCreatedAt !== null) {
        return bCreatedAt - aCreatedAt || originalOrder.get(a.id) - originalOrder.get(b.id)
      }
      if (aCreatedAt !== null) return -1
      if (bCreatedAt !== null) return 1

      const aOrdinal = getLegacyTaskOrdinal(a)
      const bOrdinal = getLegacyTaskOrdinal(b)
      if (aOrdinal !== null && bOrdinal !== null) return bOrdinal - aOrdinal

      return originalOrder.get(a.id) - originalOrder.get(b.id)
    }

    return 0
  })
}
