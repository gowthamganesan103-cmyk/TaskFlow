export const hasDuplicateTask = (tasks, candidate, excludedTaskId) =>
  tasks.some(
    (task) =>
      task.id !== excludedTaskId &&
      task.title.toLowerCase() === candidate.title.trim().toLowerCase() &&
      task.subject.toLowerCase() === candidate.subject.trim().toLowerCase() &&
      task.due === candidate.due,
  )
