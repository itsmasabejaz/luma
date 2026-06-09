package com.paandaaa.luma.data.repository

import com.paandaaa.luma.data.local.CartDao
import com.paandaaa.luma.data.local.CartItemEntity
import com.paandaaa.luma.data.local.ProductDao
import com.paandaaa.luma.data.local.ProductEntity
import com.paandaaa.luma.domain.model.ProductModel
import com.paandaaa.luma.domain.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao,
    private val productDao: ProductDao
) : CartRepository {

    override fun getCartItems(): Flow<Map<ProductModel, Int>> {
        val cartItemsFlow = cartDao.getCartItems()
        val allProductsFlow = productDao.getAllProducts()

        return combine(cartItemsFlow, allProductsFlow) { cartEntities, productEntities ->
            val productMap = productEntities.associateBy { it.id }
            val resultMap = mutableMapOf<ProductModel, Int>()

            for (cartItem in cartEntities) {
                val productEntity = productMap[cartItem.productId]
                if (productEntity != null) {
                    resultMap[productEntity.toDomain()] = cartItem.quantity
                }
            }
            resultMap
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun addToCart(productId: Int, quantity: Int) = withContext(Dispatchers.IO) {
        cartDao.addToCart(CartItemEntity(productId = productId, quantity = quantity))
    }

    override suspend fun removeFromCart(productId: Int) = withContext(Dispatchers.IO) {
        cartDao.removeFromCart(productId)
    }

    override suspend fun updateQuantity(productId: Int, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            cartDao.removeFromCart(productId)
        } else {
            cartDao.updateQuantity(productId, quantity)
        }
    }

    override suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartDao.clearCart()
    }

    private fun ProductEntity.toDomain(): ProductModel {
        return ProductModel(
            id = id,
            name = name,
            category = category,
            imageResId = imageResId,
            isFavorite = isFavorite,
            description = description,
            price = price,
            rating = rating,
            reviewsCount = reviewsCount,
            usageInstructions = usageInstructions,
            aiRecommendationReason = aiRecommendationReason,
            skinBenefits = if (skinBenefits.isEmpty()) emptyList() else skinBenefits.split(", "),
            productType = productType
        )
    }
}
