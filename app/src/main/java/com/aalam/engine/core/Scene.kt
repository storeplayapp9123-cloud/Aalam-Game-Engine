package com.aalam.engine.core

import java.util.concurrent.CopyOnWriteArrayList

data class Cube(val id: Int, val x: Float, val y: Float, val z: Float)

// UI thread badalta hai, GL thread padhta hai, isliye CopyOnWriteArrayList
class Scene {
    val cubes = CopyOnWriteArrayList<Cube>()
    @Volatile var selectedId = 0
    private var nextId = 1

    fun add() {
        var x = 0f
        var z = 0f
        // pehli khaali jagah dhoondo
        val steps = floatArrayOf(0f, 1.5f, -1.5f, 3f, -3f)
        search@ for (pz in steps) {
            for (px in steps) {
                if (cubes.none { it.x == px && it.z == pz }) {
                    x = px
                    z = pz
                    break@search
                }
            }
        }
        val cube = Cube(nextId++, x, 0f, z)
        cubes.add(cube)
        selectedId = cube.id
    }

    fun selected(): Cube? = cubes.firstOrNull { it.id == selectedId }

    fun move(dx: Float, dy: Float, dz: Float) {
        val i = cubes.indexOfFirst { it.id == selectedId }
        if (i < 0) return
        val c = cubes[i]
        cubes[i] = c.copy(x = c.x + dx, y = c.y + dy, z = c.z + dz)
    }

    fun delete() {
        cubes.removeAll { it.id == selectedId }
        selectedId = cubes.lastOrNull()?.id ?: 0
    }
}
