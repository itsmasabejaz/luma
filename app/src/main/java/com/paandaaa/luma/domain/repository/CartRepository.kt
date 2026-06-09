package com.paandaaa.luma.domain.repository

import com.paandaaa.luma.domain.model.ProductModel
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItems(): Flow<Map<ProductModel, Int>>
    suspend fun addToCart(productId: Int, quantity: Int)
    suspend fun removeFromCart(productId: Int)
    suspend fun updateQuantity(productId: Int, quantity: Int)
    suspend fun clearCart()
}
