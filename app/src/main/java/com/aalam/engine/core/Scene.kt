package com.aalam.engine.core

import java.io.File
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

    // har line: id,x,y,z
    fun save(file: File) {
        file.writeText(cubes.joinToString("\n") { "${it.id},${it.x},${it.y},${it.z}" })
    }

    fun load(file: File): Boolean {
        if (!file.exists()) return false
        val loaded = file.readLines().mapNotNull { line ->
            val p = line.split(",")
            if (p.size != 4) return@mapNotNull null
            val id = p[0].toIntOrNull() ?: return@mapNotNull null
            val x = p[1].toFloatOrNull() ?: return@mapNotNull null
            val y = p[2].toFloatOrNull() ?: return@mapNotNull null
            val z = p[3].toFloatOrNull() ?: return@mapNotNull null
            Cube(id, x, y, z)
        }
        cubes.clear()
        cubes.addAll(loaded)
        nextId = (loaded.maxOfOrNull { it.id } ?: 0) + 1
        selectedId = loaded.lastOrNull()?.id ?: 0
        return true
    }
}
