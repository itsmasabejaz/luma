package com.paandaaa.luma.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.paandaaa.luma.R
import com.paandaaa.luma.data.local.AppDatabase
import com.paandaaa.luma.data.local.ProductDao
import com.paandaaa.luma.data.local.ProductEntity
import com.paandaaa.luma.data.local.ScanDao
import com.paandaaa.luma.data.local.UserDao
import com.paandaaa.luma.data.local.CartDao
import com.paandaaa.luma.data.repository.FaceRepositoryImpl
import com.paandaaa.luma.data.repository.ProductRepositoryImpl
import com.paandaaa.luma.data.repository.SkinRepositoryImpl
import com.paandaaa.luma.data.repository.AuthRepositoryImpl
import com.paandaaa.luma.data.repository.CartRepositoryImpl
import com.paandaaa.luma.domain.repository.FaceRepository
import com.paandaaa.luma.domain.repository.ProductRepository
import com.paandaaa.luma.domain.repository.SkinRepository
import com.paandaaa.luma.domain.repository.AuthRepository
import com.paandaaa.luma.domain.repository.CartRepository
import com.paandaaa.luma.domain.usecase.GetFavoriteProductsUseCase
import com.paandaaa.luma.domain.usecase.GetProductsUseCase
import com.paandaaa.luma.domain.usecase.ToggleFavoriteUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindSkinRepository(impl: SkinRepositoryImpl): SkinRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindFaceRepository(impl: FaceRepositoryImpl): FaceRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    companion object {
        @Provides
        @Singleton
        fun provideAppDatabase(
            @ApplicationContext context: Context,
            callback: AppDatabaseCallback
        ): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "luma_db"
            )
                .fallbackToDestructiveMigration()
                .addCallback(callback)
                .build()
        }

        @Provides
        fun provideScanDao(database: AppDatabase): ScanDao {
            return database.scanDao()
        }

        @Provides
        fun provideProductDao(database: AppDatabase): ProductDao {
            return database.productDao()
        }

        @Provides
        fun provideUserDao(database: AppDatabase): UserDao {
            return database.userDao()
        }

        @Provides
        fun provideCartDao(database: AppDatabase): CartDao {
            return database.cartDao()
        }

        @Provides
        @Singleton
        fun provideGetProductsUseCase(repository: ProductRepository): GetProductsUseCase {
            return GetProductsUseCase(repository)
        }

        @Provides
        @Singleton
        fun provideToggleFavoriteUseCase(repository: ProductRepository): ToggleFavoriteUseCase {
            return ToggleFavoriteUseCase(repository)
        }

        @Provides
        @Singleton
        fun provideGetFavoriteProductsUseCase(repository: ProductRepository): GetFavoriteProductsUseCase {
            return GetFavoriteProductsUseCase(repository)
        }
    }
}

class AppDatabaseCallback @Inject constructor(
    private val productDaoProvider: Provider<ProductDao>
) : RoomDatabase.Callback() {

    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        CoroutineScope(Dispatchers.IO).launch {
            val dao = productDaoProvider.get()
            dao.getAllProducts().take(1).collect { products ->
                if (products.isEmpty()) {
                    populateDatabase(dao)
                }
            }
        }
    }

    private suspend fun populateDatabase(dao: ProductDao) {
        val initialProducts = listOf(
            ProductEntity(
                name = "CeraVe Hydrating Facial Cleanser",
                category = "Cleanser",
                imageResId = R.drawable.product_1,
                isFavorite = false,
                description = "A gentle, non-foaming cleanser that removes dirt, makeup, and oil while maintaining the skin barrier.",
                price = 15.99,
                rating = 4.8f,
                reviewsCount = 1240,
                usageInstructions = "Wet skin with lukewarm water. Massage cleanser into skin in a gentle, circular motion. Rinse.",
                aiRecommendationReason = "Gemma AI: Highly recommended for dry or normal skin types. Gently cleanses without stripping essential moisture.",
                skinBenefits = "Moisturizing, Barrier repair, Gentle cleansing",
                productType = "Facial Cleanser"
            ),
            ProductEntity(
                name = "The Ordinary Niacinamide 10%",
                category = "Serum",
                imageResId = R.drawable.ic_serum,
                isFavorite = true,
                description = "High-strength vitamin and mineral blemish formula with 10% pure Niacinamide and 1% Zinc PCA.",
                price = 6.50,
                rating = 4.6f,
                reviewsCount = 5800,
                usageInstructions = "Apply to entire face morning and evening before heavier creams.",
                aiRecommendationReason = "Gemma AI: Your acne score suggests a need for oil regulation. Niacinamide + Zinc reduces blemishes and balances sebum.",
                skinBenefits = "Oil control, Pore refining, Blemish control",
                productType = "Active Serum"
            ),
            ProductEntity(
                name = "La Roche-Posay Anthelios SPF 50",
                category = "Sunscreen",
                imageResId = R.drawable.product_2,
                isFavorite = false,
                description = "Ultra-light fluid sunscreen provides broad spectrum SPF 50 protection with a clean, weightless feel.",
                price = 30.00,
                rating = 4.9f,
                reviewsCount = 2100,
                usageInstructions = "Shake well before use. Apply generously 15 minutes before sun exposure.",
                aiRecommendationReason = "Gemma AI: Daily sunscreen is essential to prevent hyperpigmentation and protect healing blemishes from dark spots.",
                skinBenefits = "Broad spectrum protection, Anti-aging, Skin defense",
                productType = "Lightweight Fluid"
            ),
            ProductEntity(
                name = "COSRX Advanced Snail 96 Mucin Power Essence",
                category = "Serum",
                imageResId = R.drawable.ic_serum,
                isFavorite = true,
                description = "Enriched with 96.3% skin-boosting snail secretion filtrate to soothe, repair, and plump dry skin.",
                price = 21.00,
                rating = 4.8f,
                reviewsCount = 4500,
                usageInstructions = "After cleansing and toning, apply a small amount to your entire face. Gently pat to aid absorption.",
                aiRecommendationReason = "Gemma AI: Excellent for skin renewal, moisture retention, and repairing post-acne scarring.",
                skinBenefits = "Soothing, Hydration boost, Scar healing",
                productType = "Mucin Essence"
            ),
            ProductEntity(
                name = "Paula's Choice 2% BHA Liquid Exfoliant",
                category = "Exfoliator",
                imageResId = R.drawable.ic_exfoliator,
                isFavorite = true,
                description = "A unique, leave-on exfoliant with Salicylic Acid to clear pores, smooth wrinkles, and brighten skin tone.",
                price = 34.00,
                rating = 4.7f,
                reviewsCount = 9300,
                usageInstructions = "Apply once or twice daily after cleansing/toning. Lightly soak a cotton pad and apply over the entire face.",
                aiRecommendationReason = "Gemma AI: Recommended for deep pore exfoliation, blackhead clearance, and calming red blemishes.",
                skinBenefits = "Unclogs pores, Skin smoothing, Brightening",
                productType = "Salicylic Acid Exfoliant"
            ),
            ProductEntity(
                name = "Laneige Lip Sleeping Mask",
                category = "Lip Care",
                imageResId = R.drawable.ic_lip_care,
                isFavorite = true,
                description = "A leave-on lip mask that delivers intense moisture and antioxidants while you sleep for smoother lips.",
                price = 24.00,
                rating = 4.8f,
                reviewsCount = 8100,
                usageInstructions = "Apply generously to the lips in the evening and leave on overnight. Gently wipe off excess in the morning.",
                aiRecommendationReason = "Gemma AI: Perfect treatment for dry, flaky lips. Restores overnight elasticity.",
                skinBenefits = "Softening, Intense hydration, Nourishing",
                productType = "Lip Mask"
            ),
            ProductEntity(
                name = "Laneige Cream Skin Toner & Moisturizer",
                category = "Toner",
                imageResId = R.drawable.ic_toner,
                isFavorite = true,
                description = "A two-in-one hybrid that preps and hydrates skin like a cream but has the lightweight texture of a toner.",
                price = 36.00,
                rating = 4.8f,
                reviewsCount = 1900,
                usageInstructions = "Pour a small amount into hands and gently pat onto clean face and neck in the morning and evening.",
                aiRecommendationReason = "Gemma AI: Deep hydration that absorbs instantly. Recommended for dry skin barrier restoration.",
                skinBenefits = "Deep hydration, Barrier support, Softening",
                productType = "Liquid Moisturizer"
            ),
            ProductEntity(
                name = "SK-II Facial Treatment Essence",
                category = "Essence",
                imageResId = R.drawable.ic_essence,
                isFavorite = true,
                description = "A powerful treatment containing over 90% Pitera to reduce appearance of dark spots, wrinkles, and refine skin texture.",
                price = 99.00,
                rating = 4.6f,
                reviewsCount = 3100,
                usageInstructions = "Pour a few drops into the palm of your hand and press gently onto your face and neck.",
                aiRecommendationReason = "Gemma AI: Luxury treatment that enhances clarity, elasticity, and radiance through fermented yeast.",
                skinBenefits = "Anti-aging, Clarity boosting, Skin renewal",
                productType = "Fermented Essence"
            ),
            ProductEntity(
                name = "Tatcha The Dewy Skin Cream",
                category = "Moisturizer",
                imageResId = R.drawable.ic_moisturizer,
                isFavorite = true,
                description = "A rich, moisturizing cream with plumping hydration and antioxidant-packed Japanese purple rice for a dewy glow.",
                price = 72.00,
                rating = 4.9f,
                reviewsCount = 2400,
                usageInstructions = "Massage a pearl-sized amount onto face, neck, and decolletage in upward strokes.",
                aiRecommendationReason = "Gemma AI: Highly recommended for dry or aging skin. Gives a plumping, antioxidant-rich dewy glow.",
                skinBenefits = "Intense moisture, Plumping, Antioxidant protection",
                productType = "Rich Cream Moisturizer"
            ),
            ProductEntity(
                name = "Neutrogena Hydro Boost Water Gel",
                category = "Moisturizer",
                imageResId = R.drawable.ic_moisturizer,
                isFavorite = true,
                description = "A lightweight water gel moisturizer that instantly hydrates dry skin and locks it in place.",
                price = 18.99,
                rating = 4.5f,
                reviewsCount = 6500,
                usageInstructions = "Apply evenly to face and neck daily after cleansing.",
                aiRecommendationReason = "Gemma AI: Excellent oil-free hydration that is ideal for combination or oily skin types.",
                skinBenefits = "Hyaluronic hydration, Oil-free, Quick absorbing",
                productType = "Gel Moisturizer"
            ),
            ProductEntity(
                name = "The INKEY List Caffeine Eye Cream",
                category = "Eye Care",
                imageResId = R.drawable.ic_eye_care,
                isFavorite = true,
                description = "A lightweight under-eye cream that reduces puffiness, dark circles, and fine lines.",
                price = 10.99,
                rating = 4.4f,
                reviewsCount = 2200,
                usageInstructions = "Gently pat a small amount around the eye contour morning and evening.",
                aiRecommendationReason = "Gemma AI: Formulated with caffeine to instantly depuff and brighten dark circles under the eyes.",
                skinBenefits = "Depuffing, Dark circle reduction, Under-eye brightening",
                productType = "Eye Cream"
            ),
            ProductEntity(
                name = "Anua Heartleaf 77% Soothing Toner",
                category = "Toner",
                imageResId = R.drawable.ic_toner,
                isFavorite = true,
                description = "A highly soothing toner infused with 77% Heartleaf extract, perfect for acne-prone skin.",
                price = 23.00,
                rating = 4.7f,
                reviewsCount = 1450,
                usageInstructions = "After cleansing, pat gently onto the skin with hands or apply with a cotton pad.",
                aiRecommendationReason = "Gemma AI: Reduces skin redness, irritation, and controls acne breakouts.",
                skinBenefits = "Calming, Acne prevention, Redness reduction",
                productType = "Soothing Toner"
            ),
            ProductEntity(
                name = "Estée Lauder Advanced Night Repair",
                category = "Serum",
                imageResId = R.drawable.ic_serum,
                isFavorite = false,
                description = "A legendary serum that works overnight to reduce the look of multiple signs of aging.",
                price = 85.00,
                rating = 4.7f,
                reviewsCount = 3800,
                usageInstructions = "Apply a dropper full to face and neck at night before moisturizing.",
                aiRecommendationReason = "Gemma AI: Supports natural night skin repair. Excellent for wrinkle defense.",
                skinBenefits = "Fine line reduction, Nighttime recovery, Firming",
                productType = "Repair Serum"
            ),
            ProductEntity(
                name = "Glow Recipe Watermelon Glow Niacinamide Dew Drops",
                category = "Serum",
                imageResId = R.drawable.ic_serum,
                isFavorite = false,
                description = "A multi-use highlighting serum that hydrates and visibly reduces hyperpigmentation.",
                price = 35.00,
                rating = 4.6f,
                reviewsCount = 2900,
                usageInstructions = "Apply 1-2 pumps to face before moisturizer for a natural, healthy glow.",
                aiRecommendationReason = "",
                skinBenefits = "Hyperpigmentation fading, Luminous glow",
                productType = "Highlighting Serum"
            ),
            ProductEntity(
                name = "La Mer The Eye Concentrate",
                category = "Eye Care",
                imageResId = R.drawable.ic_eye_care,
                isFavorite = true,
                description = "A deeply conditioning eye cream formulated with hematite to fade dark circles and lines.",
                price = 250.00,
                rating = 4.8f,
                reviewsCount = 950,
                usageInstructions = "Dab a small amount onto applicator and sweep gently around eye area twice daily.",
                aiRecommendationReason = "Gemma AI: Luxury eye recovery to repair deep-set wrinkles and severe dark circles.",
                skinBenefits = "Dark circle treatment, Wrinkle reduction, Deep conditioning",
                productType = "Concentrated Eye Cream"
            ),
            ProductEntity(
                name = "Summer Fridays Lip Butter Balm",
                category = "Lip Care",
                imageResId = R.drawable.ic_lip_care,
                isFavorite = true,
                description = "A silky, 100% vegan lip balm that hydrates and soothes dry lips in seconds.",
                price = 24.00,
                rating = 4.9f,
                reviewsCount = 4200,
                usageInstructions = "Apply as needed throughout the day or as an overnight lip mask.",
                aiRecommendationReason = "",
                skinBenefits = "Soothing shine, Daily hydration",
                productType = "Vegan Lip Balm"
            )
        )
        dao.insertAll(initialProducts)
    }
}
