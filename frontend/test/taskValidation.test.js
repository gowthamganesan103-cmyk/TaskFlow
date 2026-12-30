import assert from 'node:assert/strict'
import test from 'node:test'
import { hasDuplicateTask } from '../src/utils/taskValidation.js'

const existingTask = {
  id: 'task-existing',
  title: 'Read chapter 4',
  subject: 'Biology',
  due: '2026-12-30',
}

test('detects an edit that duplicates another task', () => {
  const editedTask = {
    title: '  READ CHAPTER 4 ',
    subject: ' biology ',
    due: '2026-12-30',
  }

  assert.equal(hasDuplicateTask([existingTask], editedTask, 'task-being-edited'), true)
})

test('does not treat the task being edited as a duplicate of itself', () => {
  const editedTask = {
    title: 'Read chapter 4',
    subject: 'Biology',
    due: '2026-12-30',
  }

  assert.equal(hasDuplicateTask([existingTask], editedTask, existingTask.id), false)
})

test('allows tasks that differ by subject or due date', () => {
  assert.equal(
    hasDuplicateTask([existingTask], {
      title: 'Read chapter 4',
      subject: 'Chemistry',
      due: existingTask.due,
    }),
    false,
  )
  assert.equal(
    hasDuplicateTask([existingTask], {
      title: existingTask.title,
      subject: existingTask.subject,
      due: '2026-12-31',
    }),
    false,
  )
})

test('detects duplicates when existing task fields contain surrounding whitespace', () => {
  const untrimmedTask = {
    id: 'task-untrimmed',
    title: '  Read chapter 4  ',
    subject: '  Biology  ',
    due: '2026-12-30',
  }

  assert.equal(
    hasDuplicateTask([untrimmedTask], {
      title: 'read chapter 4',
      subject: 'biology',
      due: '2026-12-30',
    }),
    true,
  )
})
