package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Static Recipe Model
data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val cuisine: String, // "Asian", "Mediterranean", "Latin", "American", "European"
    val course: String, // "Appetizer", "Main Course", "Dessert"
    val difficulty: String, // "Easy", "Medium", "Hard"
    val prepTime: Int, // minutes
    val cookTime: Int, // minutes
    val servings: Int,
    val calories: Int,
    val protein: String,
    val carbs: String,
    val fat: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val tip: String,
    val rating: Double,
    val highlightColor: Long, // Color hex
    val imageUrl: String
)

// Room Entity for Saved Favorites
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val recipeId: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Room Entity for Shopping List Items
@Entity(tableName = "shopping_list")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recipeId: String,
    val recipeTitle: String,
    val name: String,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// Room Entity for User Custom Recipe Notes
@Entity(tableName = "recipe_notes")
data class RecipeNoteEntity(
    @PrimaryKey val recipeId: String,
    val noteText: String,
    val timestamp: Long = System.currentTimeMillis()
)

// DAOs
@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavoritesFlow(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipeId = :recipeId LIMIT 1)")
    fun isFavoriteFlow(recipeId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipeId = :recipeId LIMIT 1)")
    suspend fun isFavorite(recipeId: String): Boolean
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_list ORDER BY timestamp DESC")
    fun getAllShoppingItemsFlow(): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity)

    @Update
    suspend fun updateShoppingItem(item: ShoppingItemEntity)

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_list WHERE id = :id")
    suspend fun deleteShoppingItemById(id: Int)

    @Query("DELETE FROM shopping_list WHERE recipeId = :recipeId")
    suspend fun deleteItemsForRecipe(recipeId: String)
}

@Dao
interface RecipeNoteDao {
    @Query("SELECT * FROM recipe_notes WHERE recipeId = :recipeId")
    fun getNoteForRecipeFlow(recipeId: String): Flow<RecipeNoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: RecipeNoteEntity)

    @Query("DELETE FROM recipe_notes WHERE recipeId = :recipeId")
    suspend fun deleteNoteForRecipe(recipeId: String)
}

// Converters for complex types (since lists are stored in Recipe, but that is static.
// FavoriteEntity, ShoppingItemEntity, and RecipeNoteEntity only have simple types,
// so we do not even need converters for Database!)

@Database(
    entities = [FavoriteEntity::class, ShoppingItemEntity::class, RecipeNoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun recipeNoteDao(): RecipeNoteDao
}

// Static recipe list dataset
object RecipeDataProvider {
    val recipes = listOf(
        Recipe(
            id = "pho_bo",
            title = "Phở Bò Truyền Thống",
            description = "Món ăn quốc hồn quốc túy của ẩm thực Việt Nam. Nước dùng bò thanh ngọt, thơm lừng hương vị gừng, hành nướng cùng các loại thảo mộc, hòa quyện với những lát thịt bò mềm mại và bánh phở dai ngon.",
            cuisine = "Châu Á",
            course = "Món chính",
            difficulty = "Trung bình",
            prepTime = 20,
            cookTime = 180,
            servings = 4,
            calories = 450,
            protein = "30g",
            carbs = "55g",
            fat = "12g",
            ingredients = listOf(
                "1kg Xương ống bò",
                "500g Thịt nạm / gầu bò",
                "1 Củ hành tây lớn (nướng chín)",
                "50g Gừng tươi (nướng chín)",
                "3 Nhánh hoa hồi (tai vị)",
                "1 Thanh quế nhỏ",
                "2 Quả thảo quả nướng",
                "1 muỗng canh Hạt thì là",
                "500g Bánh phở tươi",
                "Thịt bò phi lê thái mỏng (để ăn tái)",
                "Hành lá, rau mùi (ngò rí), húng quế",
                "Giá đỗ, chanh, ớt tươi"
            ),
            instructions = listOf(
                "Chần xương bò trong nước sôi khoảng 10 phút để loại bỏ tạp chất và cặn bẩn, sau đó rửa lại thật sạch.",
                "Rang thơm hoa hồi, quế, thảo quả và hạt thì là trên chảo khô cho đến khi dậy mùi thơm phức.",
                "Cho xương bò, thảo mộc đã rang, hành tây nướng và gừng nướng vào nồi lớn cùng 3 lít nước.",
                "Thêm thịt nạm bò vào và hầm nhỏ lửa trong khoảng 3 tiếng, thường xuyên vớt bọt để nước dùng trong vắt.",
                "Vớt thịt nạm bò ra và thái lát mỏng. Lọc nước dùng qua rây để loại bỏ cặn xương và thảo mộc.",
                "Nêm nếm nước dùng với nước mắm ngon, muối và đường phèn cho vừa khẩu vị.",
                "Trụng bánh phở cho vào bát, xếp thịt nạm thái mỏng, thịt bò tái và hành ngò lên trên.",
                "Múc nước dùng đang sôi sùng sục dội trực tiếp lên thịt bò tái cho chín mềm. Thưởng thức nóng kèm chanh, ớt và giá đỗ."
            ),
            tip = "Nướng chín sém hành tây và gừng là bước cực kỳ quan trọng giúp nước dùng có màu vàng óng tự nhiên và hương thơm nồng ấm chuẩn vị phở xưa.",
            rating = 4.9,
            highlightColor = 0xFF2E7D32, // Deep Forest Green
            imageUrl = "https://images.unsplash.com/photo-1582878826629-29b7ad1ccd63?auto=format&fit=crop&w=800&q=80"
        ),
        Recipe(
            id = "paella",
            title = "Cơm Hải Sản Paella Tây Ban Nha",
            description = "Tuyệt tác ẩm thực của đất nước Tây Ban Nha. Hạt cơm dẻo quyện trong hương nhụy hoa nghệ tây (saffron) sang trọng, nấu cùng tôm béo, mực ống, thịt đùi gà thơm ngon và lớp cơm cháy (socarrat) giòn tan ở đáy chảo.",
            cuisine = "Địa Trung Hải",
            course = "Món chính",
            difficulty = "Khó",
            prepTime = 15,
            cookTime = 40,
            servings = 4,
            calories = 620,
            protein = "38g",
            carbs = "70g",
            fat = "18g",
            ingredients = listOf(
                "300g Gạo Bomba (hoặc gạo dẻo hạt tròn)",
                "4 Con tôm sú lớn",
                "200g Mực ống cắt khoanh",
                "200g Thịt đùi gà (cắt hạt lựu lớn)",
                "1 Quả ớt chuông đỏ (thái lát)",
                "2 Quả cà chua (nạo nhuyễn)",
                "3 Tép tỏi (băm nhỏ)",
                "1 Nhúm nhỏ nhụy hoa nghệ tây (Saffron)",
                "1 muỗng cà phê Bột ớt cay ngọt Paprika",
                "1 Lít Nước dùng hải sản",
                "100g Đậu cô ve",
                "3 muỗng canh Dầu ô liu",
                "Chanh tươi cắt múi"
            ),
            instructions = listOf(
                "Đun nóng dầu ô liu trong chảo Paella chuyên dụng bản rộng. Áp chảo thịt gà và tôm cho đến khi chín vàng, sau đó vớt tôm ra để riêng.",
                "Cho đậu cô ve và ớt chuông đỏ vào chảo xào đều trong khoảng 5 phút.",
                "Thêm tỏi băm, cà chua nạo và bột ớt Paprika vào xào chín để tạo thành hỗn hợp sốt nền sệt thơm ngon (sofrito).",
                "Cho gạo Bomba vào xào đều trong khoảng 2 phút để hạt gạo ngấm đều dầu ô liu và nước sốt sofrito.",
                "Ngâm nhụy hoa nghệ tây Saffron vào nước dùng hải sản ấm rồi đổ vào chảo. Tuyệt đối không khuấy cơm sau bước này!",
                "Simmer trên lửa vừa trong khoảng 10 phút, sau đó hạ nhỏ lửa xuống mức thấp nhất.",
                "Xếp tôm áp chảo và mực ống lên trên mặt cơm. Tiếp tục đun khoảng 10 phút đến khi nước dùng cạn hoàn toàn và cơm chín mềm.",
                "Tăng nhiệt độ lên cao trong 1-2 phút cuối để tạo lớp cơm cháy giòn rụm (socarrat) đặc trưng ở đáy chảo.",
                "Tắt bếp, đậy chảo bằng khăn sạch và để cơm nghỉ trong 5 phút. Trang trí thêm vài múi chanh tươi trước khi dùng."
            ),
            tip = "Đừng bao giờ khuấy cơm Paella sau khi đã đổ nước dùng vào! Việc khuấy sẽ giải phóng tinh bột khiến cơm bị bết dính như cháo, trong khi Paella chuẩn cần hạt cơm tơi xốp, khô ráo.",
            rating = 4.8,
            highlightColor = 0xFFE65100, // Bright Vibrant Orange
            imageUrl = "https://images.unsplash.com/photo-1534080564583-6be75777b70a?auto=format&fit=crop&w=800&q=80"
        ),
        Recipe(
            id = "tacos_pastor",
            title = "Bánh Tacos Thịt Nướng Mexico",
            description = "Món ăn đường phố biểu tượng của Mexico. Những lát thịt heo mỏng được ướp đẫm sốt ớt guajillo, bột điều đỏ achiote và các loại gia vị ấm áp, nướng xém cạnh thơm lừng rồi kẹp trong vỏ bánh ngô cùng dứa chín ngọt lịm.",
            cuisine = "Mỹ Latinh",
            course = "Món chính",
            difficulty = "Trung bình",
            prepTime = 30,
            cookTime = 25,
            servings = 6,
            calories = 380,
            protein = "24g",
            carbs = "32g",
            fat = "14g",
            ingredients = listOf(
                "1kg Thịt nạc vai heo (thái lát thật mỏng)",
                "3 Quả ớt khô Guajillo (bỏ hạt và ngâm mềm)",
                "2 muỗng canh Bột điều màu Achiote",
                "2 Tép tỏi tươi",
                "1/2 Chén Nước ép dứa tươi",
                "1/4 Chén Giấm trắng",
                "1 muỗng cà phê Kinh giới khô (oregano)",
                "1 Quả dứa chín ngọt (thái lát)",
                "Bánh ngô Tortilla loại nhỏ",
                "Hành tây trắng và rau mùi băm nhỏ",
                "Sốt Salsa xanh & chanh tươi"
            ),
            instructions = listOf(
                "Xay nhuyễn ớt Guajillo, bột điều achiote, tỏi, nước ép dứa, giấm, kinh giới khô và muối để tạo thành hỗn hợp sốt ướp mịn.",
                "Thoa đều nước sốt lên từng lát thịt heo. Bọc kín và ướp trong tủ lạnh ít nhất 4 tiếng (ngon nhất là để qua đêm).",
                "Làm nóng chảo gang hoặc vỉ nướng trên lửa lớn cùng một chút dầu ăn.",
                "Nướng thịt heo từng đợt khoảng 3-4 phút mỗi mặt cho đến khi chín vàng và có các cạnh cháy xém giòn rụm.",
                "Nướng các lát dứa trên chảo cho đến khi caramel hóa và tỏa mùi thơm ngọt, sau đó cắt dứa thành những miếng nhỏ vừa ăn.",
                "Thái nhỏ thịt heo đã nướng theo phong cách thịt kẹp Tacos đường phố.",
                "Áp chảo làm nóng các lá bánh ngô Tortilla.",
                "Xếp thịt nướng thơm phức, dứa nướng caramel ngọt ngào lên bánh Tortilla, rắc hành tây băm, rau mùi lên trên và thưởng thức kèm sốt Salsa."
            ),
            tip = "Sử dụng nước dứa tươi trong nước sốt ướp giúp thịt heo mềm mại tự nhiên nhờ các enzym bromelain, nhưng không nên ướp quá 24 tiếng để tránh thịt bị mủn.",
            rating = 4.7,
            highlightColor = 0xFFD84315, // Fire Brick Red
            imageUrl = "https://images.unsplash.com/photo-1551504734-5ee1c4a1479b?auto=format&fit=crop&w=800&q=80"
        ),
        Recipe(
            id = "tikka_masala",
            title = "Gà Nướng Sốt Cà Ri Kem Béo",
            description = "Sự giao thoa hoàn hảo giữa ẩm thực Anh và Ấn Độ. Những miếng thịt gà ướp gia vị đậm đà được nướng thơm lừng rồi quyện trong nước sốt cà ri cà chua kem tươi sánh mịn, thơm nồng nàn hương thảo mộc.",
            cuisine = "Châu Á",
            course = "Món chính",
            difficulty = "Trung bình",
            prepTime = 25,
            cookTime = 30,
            servings = 4,
            calories = 520,
            protein = "35g",
            carbs = "18g",
            fat = "28g",
            ingredients = listOf(
                "600g Thịt đùi gà (lọc xương, cắt miếng vuông)",
                "1/2 Chén Sữa chua Hy Lạp không đường",
                "1 muỗng canh Bột gia vị Garam Masala",
                "1 muỗng canh Sốt gừng tỏi băm",
                "1 muỗng cà phê Bột nghệ",
                "1 Củ hành tây lớn (băm nhỏ)",
                "1 Chén Cà chua xay nhuyễn",
                "1/2 Chén Kem tươi béo (Heavy cream)",
                "2 muỗng canh Bơ lạt hoặc bơ Ghee",
                "1 muỗng cà phê Lá cỏ cà rích khô (Kasuri Methi)",
                "Rau mùi tươi (để trang trí)"
            ),
            instructions = listOf(
                "Trộn sữa chua với một nửa gừng tỏi băm, một nửa bột Garam Masala, bột nghệ và muối. Trộn đều với thịt gà và ướp trong 1 tiếng.",
                "Nướng thịt gà trong lò nướng hoặc áp chảo trên lửa lớn cho đến khi các mặt chín vàng và hơi cháy xém nhẹ. Trút ra đĩa riêng.",
                "Đun nóng bơ trong nồi lớn. Cho hành tây vào xào cho đến khi chín mềm và ngả màu vàng nâu thơm.",
                "Thêm phần gừng tỏi băm và bột Garam Masala còn lại cùng bột ớt ngọt vào đảo đều trong 1 phút.",
                "Đổ cà chua xay nhuyễn vào và đun nhỏ lửa trong 10 phút cho đến khi nước sốt sệt lại và tiết dầu.",
                "Khuấy đều kem tươi béo và lá cỏ cà rích khô vò nhẹ vào nồi để tạo nên nước sốt màu cam óng ả, mịn màng.",
                "Cho thịt gà nướng vào nồi sốt. Đậy vung và rim nhỏ lửa khoảng 10 phút nữa cho gà thấm đẫm gia vị và mềm ngọt.",
                "Rắc rau mùi tươi lên trên và thưởng thức nóng kèm bánh mì Naan tỏi hoặc cơm trắng hạt dài Basmati thơm dẻo."
            ),
            tip = "Lá cỏ cà rích khô (Kasuri Methi) chính là bí quyết mang lại hương thơm ngọt ngào, ấm áp đặc trưng của các món cà ri tại nhà hàng Ấn Độ. Hãy chà nhẹ lá giữa hai lòng bàn tay trước khi thêm vào nồi sốt.",
            rating = 4.9,
            highlightColor = 0xFFAD1457, // Rich Magenta / Spiced Berry
            imageUrl = "https://images.unsplash.com/photo-1565557623262-b51c2513a641?auto=format&fit=crop&w=800&q=80"
        ),
        Recipe(
            id = "greek_salad",
            title = "Salad Hy Lạp Thanh Mát",
            description = "Món salad đồng quê Hy Lạp vô cùng thanh mát và tốt cho sức khỏe. Cà chua chín mọng xắt miếng kết hợp cùng dưa leo giòn rụm, hành tây đỏ cay nhẹ, quả ô liu đen bùi ngậy và một miếng phô mai Feta béo ngậy rưới dầu ô liu nguyên chất.",
            cuisine = "Địa Trung Hải",
            course = "Khai vị",
            difficulty = "Dễ",
            prepTime = 10,
            cookTime = 0,
            servings = 2,
            calories = 280,
            protein = "6g",
            carbs = "12g",
            fat = "22g",
            ingredients = listOf(
                "3 Quả cà chua chín mọng (cắt múi cau vừa ăn)",
                "1 Quả dưa leo lớn (thái lát tròn)",
                "1/2 Củ hành tây đỏ (thái lát mỏng)",
                "100g Quả ô liu đen Kalamata (nguyên quả)",
                "150g Phô mai Feta nguyên khối thượng hạng",
                "1 muỗng cà phê Kinh giới khô (oregano)",
                "3 muỗng canh Dầu ô liu nguyên chất (Extra Virgin)",
                "1 muỗng canh Giấm vang đỏ",
                "Một nhúm Muối biển tinh khiết"
            ),
            instructions = listOf(
                "Cho cà chua cắt múi, dưa leo thái lát và hành tây đỏ thái mỏng vào một chiếc tô lớn.",
                "Thêm quả ô liu đen Kalamata vào tô rau củ.",
                "Rưới dầu ô liu nguyên chất và giấm vang đỏ đều khắp hỗn hợp rau củ.",
                "Rắc một nhúm muối biển siêu nhỏ (vì phô mai Feta đã sẵn vị mặn nên nêm rất nhẹ tay).",
                "Trộn nhẹ nhàng các nguyên liệu để rau củ ngấm đều nước sốt.",
                "Đặt nguyên một khối phô mai Feta lớn lên trên cùng của đĩa salad (chuẩn phong cách làng quê Hy Lạp truyền thống).",
                "Rắc lá kinh giới khô thơm phức lên phô mai và rau củ, cuối cùng rưới thêm một chút dầu ô liu lên khối phô mai."
            ),
            tip = "Đừng bao giờ dầm nát hay bào vụn phô mai Feta! Món salad Hy Lạp nguyên bản luôn phục vụ nguyên một miếng phô mai lớn đặt phía trên, để người ăn tự bẻ từng miếng béo ngậy hòa quyện cùng rau củ thanh mát.",
            rating = 4.6,
            highlightColor = 0xFF0277BD, // Mediterranean Sky Blue
            imageUrl = "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?auto=format&fit=crop&w=800&q=80"
        )
    )
}
