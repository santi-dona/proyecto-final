package org.example

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class TipoMovimiento {
    INGRESO, EGRESO, AJUSTE;

    companion object {
        fun fromString(value: String): TipoMovimiento? = values().find { it.name.equals(value, ignoreCase = true) }
    }
}

data class HistorialInventario(
    val fecha: LocalDateTime,
    val cambio: Int,
    val cantidadFinal: Int,
    val tipoMovimiento: TipoMovimiento
)

data class Producto(
    val id: String,
    val nombre: String,
    val categoria: String,
    var cantidadActual: Int,
    val stockMinimo: Int,
    val historial: MutableList<HistorialInventario> = mutableListOf()
) {
    fun modificarCantidad(cambio: Int, tipo: TipoMovimiento) {
        val nuevaCantidad = cantidadActual + cambio
        if (nuevaCantidad < 0) {
            println("❌ Error: No se puede reducir el stock por debajo de cero para el producto '$nombre'")
            return
        }
        cantidadActual = nuevaCantidad
        historial.add(
            HistorialInventario(LocalDateTime.now(), cambio, cantidadActual, tipo)
        )
    }

    fun alertaStockBajo(): Boolean = cantidadActual < stockMinimo
}

class Inventario {
    private val productos = mutableMapOf<String, Producto>()

    fun agregarProducto(id: String, nombre: String, categoria: String, cantidad: Int, stockMinimo: Int) {
        if (id.isBlank() || nombre.isBlank() || categoria.isBlank()) {
            println("❌ Error: Los campos del producto no pueden estar vacíos.")
            return
        }
        if (cantidad < 0 || stockMinimo < 0) {
            println("❌ Error: Las cantidades no pueden ser negativas.")
            return
        }
        if (id !in productos) {
            val nuevo = Producto(id, nombre, categoria, cantidad, stockMinimo)
            nuevo.modificarCantidad(0, TipoMovimiento.AJUSTE)
            productos[id] = nuevo
        } else {
            println("⚠️ Advertencia: Ya existe un producto con ID '$id'.")
        }
    }

    fun modificarProducto(id: String, cambio: Int, tipo: TipoMovimiento?) {
        if (tipo == null) {
            println("❌ Error: Tipo de movimiento inválido.")
            return
        }
        val producto = productos[id]
        if (producto != null) {
            producto.modificarCantidad(cambio, tipo)
        } else {
            println("❌ Error: Producto con ID '$id' no encontrado.")
        }
    }

    fun historialDe(id: String): List<HistorialInventario>? = productos[id]?.historial

    fun productosBajoStock(): List<Producto> = productos.values.filter { it.alertaStockBajo() }

    fun listarProductos(): List<Producto> = productos.values.toList()

    fun buscar(nombre: String): List<Producto> = productos.values.filter {
        it.nombre.contains(nombre, ignoreCase = true)
    }
}

fun main() {
    try {
        val inventario = Inventario()

        // Productos agregados
        inventario.agregarProducto("001", "Notebook Lenovo", "Electrónica", 10, 3)
        inventario.agregarProducto("002", "PlayStation 5", "Consolas", 5, 2)
        inventario.agregarProducto("003", "Xbox Series X", "Consolas", 3, 2)
        inventario.agregarProducto("004", "Monitor Samsung 27\"", "Pantallas", 7, 2)
        inventario.agregarProducto("005", "Celular iPhone 14", "Celulares", 6, 2)
        inventario.agregarProducto("006", "Auriculares Logitech", "Audio", 15, 5)
        inventario.agregarProducto("007", "Tablet Samsung", "Tablets", 4, 2)
        inventario.agregarProducto("008", "Joystick PS5", "Accesorios", 9, 3)

        // Movimientos
        inventario.modificarProducto("001", -3, TipoMovimiento.EGRESO)
        inventario.modificarProducto("002", -1, TipoMovimiento.EGRESO)
        inventario.modificarProducto("003", 2, TipoMovimiento.INGRESO)
        inventario.modificarProducto("006", -12, TipoMovimiento.EGRESO)
        inventario.modificarProducto("008", 5, TipoMovimiento.INGRESO)

        println("\n--- Listado de Productos ---")
        inventario.listarProductos().forEach {
            println("${it.nombre} - Stock: ${it.cantidadActual}")
        }

        println("\n--- Productos en Alerta de Stock Bajo ---")
        inventario.productosBajoStock().forEach {
            println("⚠️ ${it.nombre} - Stock actual: ${it.cantidadActual}, mínimo: ${it.stockMinimo}")
        }

        println("\n--- Historial de la Notebook Lenovo ---")
        val historial = inventario.historialDe("001")
        historial?.forEach {
            val fecha = it.fecha.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            println("[$fecha] ${it.tipoMovimiento} de ${it.cambio} unidades → Total: ${it.cantidadFinal}")
        }

    } catch (e: Exception) {
        println("❌ Error inesperado: ${'$'}{e.message}")
    }
}

