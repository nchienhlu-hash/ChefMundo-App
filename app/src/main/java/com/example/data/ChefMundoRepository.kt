package com.example.data

import kotlinx.coroutines.flow.Flow

class ChefMundoRepository(
    private val favoriteDao: FavoriteDao,
    private val shoppingDao: ShoppingDao,
    private val recipeNoteDao: RecipeNoteDao
) {
    // Favorites
    val allFavorites: Flow<List<FavoriteEntity>> = favoriteDao.getAllFavoritesFlow()
    
    fun isFavorite(recipeId: String): Flow<Boolean> = favoriteDao.isFavoriteFlow(recipeId)
    
    suspend fun toggleFavorite(recipeId: String) {
        val exists = favoriteDao.isFavorite(recipeId)
        if (exists) {
            favoriteDao.deleteFavorite(FavoriteEntity(recipeId))
        } else {
            favoriteDao.insertFavorite(FavoriteEntity(recipeId))
        }
    }
    
    // Shopping List
    val allShoppingItems: Flow<List<ShoppingItemEntity>> = shoppingDao.getAllShoppingItemsFlow()
    
    suspend fun addIngredientsToShoppingList(recipe: Recipe) {
        recipe.ingredients.forEach { ingredient ->
            shoppingDao.insertShoppingItem(
                ShoppingItemEntity(
                    recipeId = recipe.id,
                    recipeTitle = recipe.title,
                    name = ingredient,
                    isCompleted = false
                )
            )
        }
    }
    
    suspend fun toggleShoppingItem(item: ShoppingItemEntity) {
        shoppingDao.updateShoppingItem(item.copy(isCompleted = !item.isCompleted))
    }
    
    suspend fun addManualShoppingItem(name: String) {
        shoppingDao.insertShoppingItem(
            ShoppingItemEntity(
                recipeId = "manual",
                recipeTitle = "Personal Groceries",
                name = name,
                isCompleted = false
            )
        )
    }
    
    suspend fun deleteShoppingItem(item: ShoppingItemEntity) {
        shoppingDao.deleteShoppingItem(item)
    }
    
    suspend fun deleteShoppingItemById(id: Int) {
        shoppingDao.deleteShoppingItemById(id)
    }
    
    // Recipe Notes
    fun getNoteForRecipe(recipeId: String): Flow<RecipeNoteEntity?> = recipeNoteDao.getNoteForRecipeFlow(recipeId)
    
    suspend fun saveRecipeNote(recipeId: String, noteText: String) {
        if (noteText.isBlank()) {
            recipeNoteDao.deleteNoteForRecipe(recipeId)
        } else {
            recipeNoteDao.saveNote(RecipeNoteEntity(recipeId, noteText))
        }
    }
}
