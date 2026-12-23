import assert from 'node:assert/strict'
import test from 'node:test'
import { sortTasks } from '../src/utils/taskSorting.js'

test('newest sort uses creation timestamps for UUID task IDs', () => {
  const olderTask = {
    id: 'task-8f81b902-older',
    createdAt: '2026-12-22T09:00:00.000Z',
  }
  const newerTask = {
    id: 'task-bf712ef4-newer',
    createdAt: '2026-12-23T09:00:00.000Z',
  }

  assert.deepEqual(sortTasks([olderTask, newerTask], 'newest'), [
    newerTask,
    olderTask,
  ])
})

test('newest sort puts timestamped tasks before legacy tasks', () => {
  const legacyTask = { id: 'task-2' }
  const newTask = {
    id: 'task-uuid',
    createdAt: '2026-12-23T09:00:00.000Z',
  }

  assert.deepEqual(sortTasks([legacyTask, newTask], 'newest'), [
    newTask,
    legacyTask,
  ])
})

test('newest sort preserves legacy numeric task ordering', () => {
  const tasks = [{ id: 'task-0' }, { id: 'task-2' }, { id: 'task-1' }]

  assert.deepEqual(sortTasks(tasks, 'newest'), [
    tasks[1],
    tasks[2],
    tasks[0],
  ])
})

test('newest sort does not mutate tasks without timestamps or numeric IDs', () => {
  const tasks = [{ id: 'task-old' }, { id: 'task-new' }]

  assert.deepEqual(sortTasks(tasks, 'newest'), tasks)
  assert.deepEqual(tasks, [{ id: 'task-old' }, { id: 'task-new' }])
})
