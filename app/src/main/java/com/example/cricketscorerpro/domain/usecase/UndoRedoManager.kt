package com.example.cricketscorerpro.domain.usecase

import com.example.cricketscorerpro.data.local.entity.BallEventEntity



/**
 * In-memory undo/redo stack for live scoring.
 * Operates on snapshots of BallEventEntity lists (the ball history).
 * On undo: removes last event from DB and rebuilds state.
 * On redo: re-inserts the removed event.
 */

class UndoRedoManager constructor() {
    private val undoStack = ArrayDeque<BallEventEntity>()
    private val redoStack = ArrayDeque<BallEventEntity>()

    fun pushUndo(event: BallEventEntity) {
        undoStack.addLast(event)
        redoStack.clear() // new action clears redo
    }

    fun peekUndo(): BallEventEntity? = undoStack.lastOrNull()

    fun popUndo(): BallEventEntity? {
        val event = undoStack.removeLastOrNull() ?: return null
        redoStack.addLast(event)
        return event
    }

    fun popRedo(): BallEventEntity? {
        val event = redoStack.removeLastOrNull() ?: return null
        undoStack.addLast(event)
        return event
    }

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
