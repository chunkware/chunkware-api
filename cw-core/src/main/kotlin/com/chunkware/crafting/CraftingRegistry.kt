package com.chunkware.crafting

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface CraftingRegistry {
    suspend fun register(recipe: CraftingRecipe)
    suspend fun unregister(id: String)
    fun findById(id: String): CraftingRecipe?
    fun getAll(): Collection<CraftingRecipe>
}

class InMemoryCraftingRegistry : CraftingRegistry {
    private val map = mutableMapOf<String, CraftingRecipe>()
    private val mutex = Mutex()

    override suspend fun register(recipe: CraftingRecipe) {
        mutex.withLock { map[recipe.id] = recipe }
    }

    override suspend fun unregister(id: String) {
        mutex.withLock { map.remove(id) }
    }

    override fun findById(id: String): CraftingRecipe? = map[id]

    override fun getAll(): Collection<CraftingRecipe> = map.values.toList()
}
