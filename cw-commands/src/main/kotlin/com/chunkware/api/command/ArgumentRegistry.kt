package com.chunkware.api.command.args

import org.bukkit.Material
import org.bukkit.entity.Player
import kotlin.reflect.KClass

object ArgumentRegistry {
    private val resolvers = mutableMapOf<KClass<*>, ArgumentResolver<*>>()

    init {
        // Rejestracja domyślnych typów przy starcie
        register(Player::class, PlayerResolver())
        register(Int::class, IntResolver())
        register(Material::class, MaterialResolver())
    }

    fun <T : Any> register(clazz: KClass<T>, resolver: ArgumentResolver<T>) {
        resolvers[clazz] = resolver
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(clazz: KClass<T>): ArgumentResolver<T>? {
        return resolvers[clazz] as? ArgumentResolver<T>
    }
}