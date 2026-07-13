package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppTab {
    DISCOVER, FAVORITES, SHOPPING, WEBSITE
}

class ChefMundoViewModel(private val repository: ChefMundoRepository) : ViewModel() {

    // UI state for navigation
    private val _currentTab = MutableStateFlow(AppTab.DISCOVER)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedRecipeId = MutableStateFlow<String?>(null)
    val selectedRecipeId: StateFlow<String?> = _selectedRecipeId.asStateFlow()

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCuisine = MutableStateFlow("Tất Cả")
    val selectedCuisine: StateFlow<String> = _selectedCuisine.asStateFlow()

    // Master recipes list
    val allRecipes = RecipeDataProvider.recipes

    // Filtered recipes
    val filteredRecipes: StateFlow<List<Recipe>> = combine(
        _searchQuery,
        _selectedCuisine
    ) { query, cuisine ->
        allRecipes.filter { recipe ->
            val matchesSearch = recipe.title.contains(query, ignoreCase = true) ||
                    recipe.description.contains(query, ignoreCase = true) ||
                    recipe.ingredients.any { it.contains(query, ignoreCase = true) }
            val matchesCuisine = cuisine == "Tất Cả" || recipe.cuisine.equals(cuisine, ignoreCase = true)
            matchesSearch && matchesCuisine
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allRecipes)

    // Favorites
    val favoriteIds: StateFlow<Set<String>> = repository.allFavorites
        .map { list -> list.map { it.recipeId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteRecipes: StateFlow<List<Recipe>> = favoriteIds.map { favs ->
        allRecipes.filter { it.id in favs }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Shopping List
    val shoppingList: StateFlow<List<ShoppingItemEntity>> = repository.allShoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently selected recipe details
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipeId.map { id ->
        allRecipes.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Custom recipe notes flow
    val currentRecipeNote: StateFlow<String> = _selectedRecipeId.flatMapLatest { id ->
        if (id == null) flowOf("")
        else repository.getNoteForRecipe(id).map { it?.noteText ?: "" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    // Interactive Instruction Step Mode
    private val _activeStepIndex = MutableStateFlow(0)
    val activeStepIndex: StateFlow<Int> = _activeStepIndex.asStateFlow()

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
        // If switching tabs, clear selected recipe to go back to list
        if (tab != AppTab.DISCOVER) {
            _selectedRecipeId.value = null
        }
    }

    fun selectRecipe(recipeId: String?) {
        _selectedRecipeId.value = recipeId
        _activeStepIndex.value = 0 // reset step counter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCuisine(cuisine: String) {
        _selectedCuisine.value = cuisine
    }

    fun toggleFavorite(recipeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(recipeId)
        }
    }

    // Shopping actions
    fun addIngredientsToShopping(recipe: Recipe) {
        viewModelScope.launch {
            repository.addIngredientsToShoppingList(recipe)
        }
    }

    fun toggleShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            repository.toggleShoppingItem(item)
        }
    }

    fun addManualShoppingItem(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addManualShoppingItem(name)
        }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
        }
    }

    fun deleteShoppingItemById(id: Int) {
        viewModelScope.launch {
            repository.deleteShoppingItemById(id)
        }
    }

    // Notes
    fun saveRecipeNote(recipeId: String, noteText: String) {
        viewModelScope.launch {
            repository.saveRecipeNote(recipeId, noteText)
        }
    }

    // Instruction step actions
    fun setStepIndex(index: Int) {
        _activeStepIndex.value = index
    }

    fun nextStep(maxSteps: Int) {
        if (_activeStepIndex.value < maxSteps - 1) {
            _activeStepIndex.value += 1
        }
    }

    fun prevStep() {
        if (_activeStepIndex.value > 0) {
            _activeStepIndex.value -= 1
        }
    }
}

// Factory for ViewModel
class ChefMundoViewModelFactory(private val repository: ChefMundoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChefMundoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChefMundoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
