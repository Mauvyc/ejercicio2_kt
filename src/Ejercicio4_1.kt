

open class Cuenta(
    protected var saldo: Float,
    protected var tasaAnual: Float
) {
    protected var numeroConsignaciones: Int = 0
    protected var numeroRetiros: Int = 0
    protected var comisionMensual: Float = 0.0f

    open fun consignar(cantidad: Float) {
        if (cantidad > 0) {
            saldo += cantidad
            numeroConsignaciones++
        }
    }

    open fun retirar(cantidad: Float) {
        if (cantidad > 0 && cantidad <= saldo) {
            saldo -= cantidad
            numeroRetiros++
        }
    }

    fun calcularInteresMensual() {
        val interesMensual = saldo * (tasaAnual / 12f / 100f)
        saldo += interesMensual
    }

    open fun extractoMensual() {
        saldo -= comisionMensual
        calcularInteresMensual()
    }

    open fun imprimir() {
        println("Saldo: $saldo")
        println("Número de consignaciones: $numeroConsignaciones")
        println("Número de retiros: $numeroRetiros")
        println("Tasa anual: $tasaAnual%")
        println("Comisión mensual: $comisionMensual")
    }
}

class CuentaAhorros(
    saldoInicial: Float,
    tasaAnual: Float
) : Cuenta(saldoInicial, tasaAnual) {

    private var activa: Boolean = saldo >= 10000

    override fun consignar(cantidad: Float) {
        if (activa) {
            super.consignar(cantidad)
            actualizarEstadoCuenta()
        } else {
            println("La cuenta de ahorros está inactiva. No se puede consignar.")
        }
    }

    override fun retirar(cantidad: Float) {
        if (activa) {
            super.retirar(cantidad)
            actualizarEstadoCuenta()
        } else {
            println("La cuenta de ahorros está inactiva. No se puede retirar.")
        }
    }

    override fun extractoMensual() {
        if (numeroRetiros > 4) {
            comisionMensual += (numeroRetiros - 4) * 1000.0f
        }
        super.extractoMensual()
        actualizarEstadoCuenta()
    }

    override fun imprimir() {
        println("Cuenta de Ahorros:")
        println("Saldo: $saldo")
        println("Comisión mensual: $comisionMensual")
        println("Número de transacciones: ${numeroConsignaciones + numeroRetiros}")
        println("Estado de la cuenta: ${if (activa) "Activa" else "Inactiva"}")
    }

    private fun actualizarEstadoCuenta() {
        activa = saldo >= 10000
    }
}

class CuentaCorriente(
    saldoInicial: Float,
    tasaAnual: Float
) : Cuenta(saldoInicial, tasaAnual) {

    private var sobregiro: Float = 0.0f

    override fun retirar(cantidad: Float) {
        if (cantidad > 0) {
            if (cantidad <= saldo) {
                saldo -= cantidad
            } else {
                sobregiro += cantidad - saldo
                saldo = 0.0f
            }
            numeroRetiros++
        }
    }

    override fun consignar(cantidad: Float) {
        if (cantidad > 0) {
            if (sobregiro > 0) {
                if (cantidad >= sobregiro) {
                    val restante = cantidad - sobregiro
                    sobregiro = 0.0f
                    saldo += restante
                } else {
                    sobregiro -= cantidad
                }
            } else {
                saldo += cantidad
            }
            numeroConsignaciones++
        }
    }

    override fun extractoMensual() {
        super.extractoMensual()
    }

    override fun imprimir() {
        println("Cuenta Corriente:")
        println("Saldo: $saldo")
        println("Comisión mensual: $comisionMensual")
        println("Número de transacciones: ${numeroConsignaciones + numeroRetiros}")
        println("Sobregiro: $sobregiro")
    }
}

fun main() {
    val cuentaAhorros = CuentaAhorros(15490.0f, 5.0f)

    println("=== Operaciones en Cuenta de Ahorros ===")
    cuentaAhorros.consignar(2200.0f)
    cuentaAhorros.retirar(350.0f)
    cuentaAhorros.retirar(300.0f)
    cuentaAhorros.retirar(200.0f)
    cuentaAhorros.retirar(200.0f)
    cuentaAhorros.retirar(50.0f)

    cuentaAhorros.extractoMensual()
    cuentaAhorros.imprimir()
    
}
