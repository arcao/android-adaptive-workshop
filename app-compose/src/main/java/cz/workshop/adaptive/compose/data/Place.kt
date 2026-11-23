package cz.workshop.adaptive.compose.data

import androidx.compose.ui.graphics.Color

data class Place(
    val id: Int,
    val name: String,
    val region: String,
    val description: String,
    val color: Color,
)

object PlaceRepository {
    val places = listOf(
        Place(1, "Sněžka", "Krkonoše", "Nejvyšší hora Česka (1603 m). Na vrchol vede lanovka z Pece pod Sněžkou i několik turistických tras.", Color(0xFF5C6BC0)),
        Place(2, "Pravčická brána", "České Švýcarsko", "Největší přirozená skalní brána v Evropě. Rozpětí oblouku je 26,5 metru.", Color(0xFFFF7043)),
        Place(3, "Macocha", "Moravský kras", "Propast hluboká 138 metrů, kterou protéká Punkva. Spojuje Punkevní jeskyně s povrchem.", Color(0xFF26A69A)),
        Place(4, "Lednice", "Jižní Morava", "Zámek a rozsáhlý park, součást Lednicko-valtického areálu zapsaného na seznamu UNESCO.", Color(0xFFAB47BC)),
        Place(5, "Karlštejn", "Střední Čechy", "Gotický hrad založený Karlem IV. jako místo pro uložení korunovačních klenotů.", Color(0xFF8D6E63)),
        Place(6, "Šumava", "Jižní Čechy", "Rozsáhlé lesy, rašeliniště a ledovcová jezera. Největší národní park v Česku.", Color(0xFF66BB6A)),
        Place(7, "Český Krumlov", "Jižní Čechy", "Historické centrum s druhým největším zámeckým komplexem v Česku.", Color(0xFFEF5350)),
        Place(8, "Ještěd", "Liberecko", "Vrchol s ikonickým hotelem a vysílačem, který je národní kulturní památkou.", Color(0xFF42A5F5)),
    )

    fun byId(id: Int): Place? = places.firstOrNull { it.id == id }
}
