package com.aalam.engine.core

import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

enum class Shape { CUBE, SPHERE, PLANE }

data class SceneObject(
    val id: Int, val shape: Shape,
    val x: Float, val y: Float, val z: Float,
    val size: Float = 1f, val color: Int = 0
) {
    val name get() = shape.name.lowercase().replaceFirstChar { it.uppercase() } + " " + id
}

// UI thread badalta hai, GL thread padhta hai, isliye CopyOnWriteArrayList
class Scene {
    val objects = CopyOnWriteArrayList<SceneObject>()
    @Volatile var selectedId = 0
    private var nextId = 1

    fun add(shape: Shape) {
        // pehli khaali jagah dhoondo
        val steps = floatArrayOf(0f, 1.5f, -1.5f, 3f, -3f)
        val spot = steps.flatMap { z -> steps.map { x -> x to z } }
            .firstOrNull { (x, z) -> objects.none { it.x == x && it.z == z } } ?: (0f to 0f)
        val item = SceneObject(nextId, shape, spot.first, 0f, spot.second, color = nextId % 6)
        nextId++
        objects.add(item)
        selectedId = item.id
    }

    fun selected(): SceneObject? = objects.firstOrNull { it.id == selectedId }

    private fun change(edit: (SceneObject) -> SceneObject) {
        val i = objects.indexOfFirst { it.id == selectedId }
        if (i >= 0) objects[i] = edit(objects[i])
    }

    fun move(dx: Float, dy: Float, dz: Float) =
        change { it.copy(x = it.x + dx, y = it.y + dy, z = it.z + dz) }

    fun resize(delta: Float) = change { it.copy(size = (it.size + delta).coerceIn(0.5f, 5f)) }

    fun nextColor() = change { it.copy(color = (it.color + 1) % 6) }

    fun delete() {
        objects.removeAll { it.id == selectedId }
        selectedId = objects.lastOrNull()?.id ?: 0
    }

    // har line: id,shape,x,y,z,size,color
    fun save(file: File) {
        file.writeText(objects.joinToString("\n") {
            "${it.id},${it.shape},${it.x},${it.y},${it.z},${it.size},${it.color}"
        })
    }

    fun load(file: File): Boolean {
        if (!file.exists()) return false
        val loaded = file.readLines().mapNotNull { line ->
            try {
                val p = line.split(",")
                SceneObject(
                    p[0].toInt(), Shape.valueOf(p[1]),
                    p[2].toFloat(), p[3].toFloat(), p[4].toFloat(),
                    p[5].toFloat(), p[6].toInt().coerceIn(0, 5)
                )
            } catch (e: Exception) {
                null
            }
        }
        objects.clear()
        objects.addAll(loaded)
        nextId = (loaded.maxOfOrNull { it.id } ?: 0) + 1
        selectedId = loaded.lastOrNull()?.id ?: 0
        return true
    }
}
