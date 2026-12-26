package com.example.pasartani.presentation.actors.petani

import com.example.pasartani.data.repository.B2BOrderFirestore

/** Saldo yang bisa ditarik hanya berasal dari pesanan yang dananya sudah cair. */
fun calculateWithdrawableBalance(orders: List<B2BOrderFirestore>): Long =
    orders.filter { it.orderStatus == "RELEASED" }.sumOf { it.netFarmerAmount }

fun canWithdraw(balance: Long): Boolean = balance > 0L
