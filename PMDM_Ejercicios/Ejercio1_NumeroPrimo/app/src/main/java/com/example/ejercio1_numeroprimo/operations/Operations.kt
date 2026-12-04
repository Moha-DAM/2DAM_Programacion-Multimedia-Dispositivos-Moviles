package com.example.ejercio1_numeroprimo.operations

class Operations {

    /* Un número primo es un número entero mayor que 1
        que solo se puede dividir exactamente entre 1 y entre sí mismo
     */

    fun esPrimo(number: Int): Boolean {
        if (number < 2) {
            return false
        }

        for (i in 2 until number) {
            if (number % i == 0) {
                return false
            }
        }

        return true
    }
}