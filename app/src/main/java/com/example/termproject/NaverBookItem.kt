import java.io.Serializable

data class NaverBookItem(
    val title: String,
    val author: String,
    val publisher: String,
    val pubdate: String,
    val image: String,
    val description: String,
    val isbn: String? = null
) : Serializable
