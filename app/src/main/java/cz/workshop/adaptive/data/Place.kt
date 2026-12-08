package cz.workshop.adaptive.data

/** Společná data všech ukázek. Barva je ARGB Int, aby šla použít ve Views i v Compose (Color(place.color)). */
data class Place(
    val id: Int,
    val name: String,
    val region: String,
    val description: String,
    val color: Int,
)

object PlaceRepository {
    val places = listOf(
        Place(1, "Sněžka", "Krkonoše", "Nejvyšší hora Česka (1603 m). Na vrchol vede lanovka z Pece pod Sněžkou i několik turistických tras.", 0xFF5C6BC0.toInt()),
        Place(2, "Pravčická brána", "České Švýcarsko", "Největší přirozená skalní brána v Evropě. Rozpětí oblouku je 26,5 metru.", 0xFFFF7043.toInt()),
        Place(3, "Macocha", "Moravský kras", "Propast hluboká 138 metrů, kterou protéká Punkva. Spojuje Punkevní jeskyně s povrchem.", 0xFF26A69A.toInt()),
        Place(4, "Lednice", "Jižní Morava", "Zámek a rozsáhlý park, součást Lednicko-valtického areálu zapsaného na seznamu UNESCO.", 0xFFAB47BC.toInt()),
        Place(5, "Karlštejn", "Střední Čechy", "Gotický hrad založený Karlem IV. jako místo pro uložení korunovačních klenotů.", 0xFF8D6E63.toInt()),
        Place(6, "Šumava", "Jižní Čechy", "Rozsáhlé lesy, rašeliniště a ledovcová jezera. Největší národní park v Česku.", 0xFF66BB6A.toInt()),
        Place(7, "Český Krumlov", "Jižní Čechy", "Historické centrum s druhým největším zámeckým komplexem v Česku.", 0xFFEF5350.toInt()),
        Place(8, "Ještěd", "Liberecko", "Vrchol s ikonickým hotelem a vysílačem, který je národní kulturní památkou.", 0xFF42A5F5.toInt()),
    )

    fun byId(id: Int): Place? = places.firstOrNull { it.id == id }
}
