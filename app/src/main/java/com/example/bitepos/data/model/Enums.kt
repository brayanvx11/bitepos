package com.example.bitepos.data.model

enum class Rol {
    ADMIN,
    COCINERO
}

enum class TipoConsumo(val label: String) {
    COMER_AQUI("Para comer aquí"),
    PARA_LLEVAR("Para llevar")
}

enum class MetodoPago(val label: String) {
    EFECTIVO("Efectivo"),
    TRANSFERENCIA("Transferencia"),
    TARJETA("Tarjeta")
}

enum class EstadoOrden {
    ACTIVA,
    ENTREGADA,
    CANCELADA
}
