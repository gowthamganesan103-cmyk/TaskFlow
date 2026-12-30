export const hasDuplicateTask = (tasks, candidate, excludedTaskId) =>
  tasks.some(
    (task) =>
      task.id !== excludedTaskId &&
      task.title.trim().toLowerCase() === candidate.title.trim().toLowerCase() &&
      task.subject.trim().toLowerCase() === candidate.subject.trim().toLowerCase() &&
      task.due === candidate.due,
  )
