package com.chunkware.api.gui

import com.chunkware.api.core.util.toComponent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

/**
 * Pojedynczy element w GUI. Trzyma Item oraz Akcję, która ma się wykonać po kliknięciu.
 */
data class GuiItem(
    val itemStack: ItemStack,
    val action: (InventoryClickEvent) -> Unit // Lambda, która wykona się po kliknięciu
)

/**
 * Główne okno menu.
 */
class GuiWindow(
    rows: Int,
    title: String
) : InventoryHolder {

    private val inventory: Inventory = Bukkit.createInventory(this, rows * 9, title.toComponent())
    private val items = mutableMapOf<Int, GuiItem>()

    override fun getInventory(): Inventory = inventory

    /**
     * Ustawia item w konkretnym slocie z akcją.
     */
    fun setItem(slot: Int, item: ItemStack, action: (InventoryClickEvent) -> Unit) {
        inventory.setItem(slot, item)
        items[slot] = GuiItem(item, action)
    }

    /**
     * Ustawia item bez akcji (dekoracja).
     */
    fun setItem(slot: Int, item: ItemStack) {
        inventory.setItem(slot, item)
        // Pusta akcja, żeby nie dało się wyjąć itemu
        items[slot] = GuiItem(item) { }
    }

    /**
     * Wypełnia całe tło jednym itemem (np. szybami).
     */
    fun fill(item: ItemStack) {
        for (i in 0 until inventory.size) {
            if (!items.containsKey(i)) {
                setItem(i, item)
            }
        }
    }

    /**
     * Otwiera GUI dla gracza.
     */
    fun open(player: Player) {
        player.openInventory(inventory)
    }

    /**
     * Metoda wywoływana przez Listener, gdy nastąpi kliknięcie.
     */
    fun handleClick(event: InventoryClickEvent) {
        // Anulujemy event, żeby gracz nie kradł itemów z GUI
        event.isCancelled = true

        val slot = event.rawSlot
        val guiItem = items[slot]

        // Jeśli w tym slocie jest zdefiniowana akcja, wykonujemy ją
        guiItem?.action?.invoke(event)
    }
}