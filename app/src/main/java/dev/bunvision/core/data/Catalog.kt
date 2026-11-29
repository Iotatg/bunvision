package dev.bunvision.core.data

import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.Title
import dev.bunvision.core.model.TitleKind

/**
 * The bundled catalog.
 *
 * Every entry here is a real, legally streamable public-domain / openly
 * licensed film hosted by the Internet Archive. Nothing is scraped, nothing
 * is re-hosted, and the stream URL points straight at archive.org so the
 * rights holder keeps the delivery.
 *
 * Swap this for [dev.bunvision.core.data.source.JellyfinSource] to serve your
 * own licensed library instead.
 */
object Catalog {

    private const val IMG = "https://archive.org/services/img/"
    private const val DL = "https://archive.org/download/"

    private fun film(
        archiveId: String,
        title: String,
        year: Int,
        runtime: Int,
        genres: List<String>,
        tagline: String,
        synopsis: String,
        score: Double,
        streamFile: String?,
        cast: List<String> = emptyList(),
    ): Title = Title(
        id = archiveId,
        title = title,
        year = year,
        runtimeMinutes = runtime,
        genres = genres,
        tagline = tagline,
        synopsis = synopsis,
        posterUrl = IMG + archiveId,
        backdropUrl = IMG + archiveId,
        score = score,
        kind = TitleKind.MOVIE,
        source = "archive",
        streamUrl = streamFile?.let { DL + archiveId + "/" + it },
        archiveId = archiveId,
        cast = cast,
    )

    val hisGirlFriday = film(
        archiveId = "his_girl_friday",
        title = "His Girl Friday",
        year = 1940,
        runtime = 92,
        genres = listOf("Comedy", "Romance"),
        tagline = "Deadline journalism, at full volume.",
        synopsis = "A newspaper editor will say, promise and sabotage anything to stop his star reporter — and ex-wife — from leaving the paper for a quiet new life. Over one afternoon the newsroom turns into a boxing ring with better dialogue.",
        score = 8.0,
        streamFile = "his_girl_friday.mp4",
        cast = listOf("Cary Grant", "Rosalind Russell", "Ralph Bellamy"),
    )

    val suddenly = film(
        archiveId = "suddenly",
        title = "Suddenly",
        year = 1954,
        runtime = 75,
        genres = listOf("Thriller", "Crime"),
        tagline = "A quiet town. A very loud plan.",
        synopsis = "Three men take over a hilltop house overlooking a small California town. Their luggage is not luggage, and the motorcade due to pass below in the morning is the reason they came.",
        score = 6.9,
        streamFile = "suddenly.mp4",
        cast = listOf("Frank Sinatra", "Sterling Hayden", "James Gleason"),
    )

    val theStranger = film(
        archiveId = "TheStranger_0",
        title = "The Stranger",
        year = 1946,
        runtime = 95,
        genres = listOf("Noir", "Thriller"),
        tagline = "The perfect hiding place is a small town.",
        synopsis = "A war-crimes investigator follows a fugitive to a sleepy New England village, where the beloved schoolmaster keeps the clock tower running and a secret under the floorboards.",
        score = 7.3,
        streamFile = "The_Stranger.mp4",
        cast = listOf("Orson Welles", "Loretta Young", "Edward G. Robinson"),
    )

    val mclintock = film(
        archiveId = "mclintok_widescreen",
        title = "McLintock!",
        year = 1963,
        runtime = 127,
        genres = listOf("Western", "Comedy"),
        tagline = "The whole valley is invited to the divorce.",
        synopsis = "A cattle baron's estranged wife returns to town with papers and a plan, and every rancher, shopkeeper and bystander picks a side before the mud pit settles it.",
        score = 7.0,
        streamFile = "McLintock.mp4",
        cast = listOf("John Wayne", "Maureen O'Hara", "Yvonne De Carlo"),
    )

    val sita = film(
        archiveId = "Sita_Sings_the_Blues",
        title = "Sita Sings the Blues",
        year = 2008,
        runtime = 82,
        genres = listOf("Animation", "Musical"),
        tagline = "The Ramayana, in three drawing styles and one broken heart.",
        synopsis = "An ancient epic retold through shadow puppets, crisp vector animation and 1920s jazz vocals — while a narrator argues with the story she is telling.",
        score = 7.2,
        streamFile = "SITA_SINGS_MOVIE_ONLY.mp4",
        cast = listOf("Annette Hanshaw", "Nina Paley"),
    )

    val jungleBook = film(
        archiveId = "JungleBook",
        title = "Jungle Book",
        year = 1942,
        runtime = 108,
        genres = listOf("Adventure", "Family"),
        tagline = "Raised by wolves. Wanted by men.",
        synopsis = "Mowgli grows up between two laws — the jungle's and the village's — and discovers that belonging to either one costs something.",
        score = 6.6,
        streamFile = "Jungle_Book.mp4",
        cast = listOf("Sabu", "Joseph Calleia", "Rosemary DeCamp"),
    )

    val hauntedHill = film(
        archiveId = "house_on_haunted_hill_ipod",
        title = "House on Haunted Hill",
        year = 1959,
        runtime = 75,
        genres = listOf("Horror", "Mystery"),
        tagline = "Ten thousand dollars. One night. No promises.",
        synopsis = "An eccentric millionaire invites five strangers to survive a single night in a house with a history. The doors lock at midnight, and the guests start wondering who wrote the guest list.",
        score = 6.9,
        streamFile = "house_on_haunted_hill.mp4",
        cast = listOf("Vincent Price", "Carol Ohmart", "Elisha Cook Jr."),
    )

    val dressedToKill = film(
        archiveId = "dressed_to_kill",
        title = "Dressed to Kill",
        year = 1946,
        runtime = 76,
        genres = listOf("Mystery", "Crime"),
        tagline = "Three music boxes. One fortune. No time.",
        synopsis = "Bank plates are hidden inside three identical music boxes, and a killer is collecting the set. Holmes and Watson have to work out which tune opens the door.",
        score = 6.5,
        streamFile = "dressed_to_kill.mp4",
        cast = listOf("Basil Rathbone", "Nigel Bruce", "Patricia Morison"),
    )

    val brunette = film(
        archiveId = "my_favorite_brunette",
        title = "My Favorite Brunette",
        year = 1947,
        runtime = 87,
        genres = listOf("Comedy", "Crime"),
        tagline = "He wanted to be a detective. He got the case.",
        synopsis = "A baby photographer is mistaken for a private eye, hired by a woman with a problem, and dropped into a kidnapping plot he is wildly unqualified to solve.",
        score = 6.6,
        streamFile = "my_favorite_brunette.mp4",
        cast = listOf("Bob Hope", "Dorothy Lamour", "Peter Lorre"),
    )

    val chaplin = film(
        archiveId = "charlie_chaplin_film_fest",
        title = "Charlie Chaplin Festival",
        year = 1938,
        runtime = 90,
        genres = listOf("Comedy", "Classic"),
        tagline = "The Tramp, in four movements.",
        synopsis = "A festival of Chaplin's early shorts: the Tramp at his most precise, most petty, and — always at the last second — most human.",
        score = 7.6,
        streamFile = "charlie_chaplin_film_fest.mp4",
        cast = listOf("Charlie Chaplin"),
    )

    val utopia = film(
        archiveId = "utopia",
        title = "Utopia",
        year = 1951,
        runtime = 93,
        genres = listOf("Comedy", "Adventure"),
        tagline = "They inherited a boat. And a map. Unfortunately.",
        synopsis = "Laurel and Hardy sail off with an inheritance and a treasure map, and land directly inside a nuclear test zone with a new best friend who will not stop cooking.",
        score = 5.7,
        streamFile = "Utopia.mp4",
        cast = listOf("Stan Laurel", "Oliver Hardy", "Suzy Delair"),
    )

    val prehistoricWomen = film(
        archiveId = "VoyagetothePlanetofPrehistoricWomen",
        title = "Voyage to the Planet of Prehistoric Women",
        year = 1967,
        runtime = 78,
        genres = listOf("Sci-Fi", "B-Movie"),
        tagline = "Venus has a welcoming committee.",
        synopsis = "A rescue crew sets down on Venus and finds a tribe of telepathic women who worship a pterodactyl and do not appreciate visitors.",
        score = 3.6,
        streamFile = null,
        cast = listOf("Mamie Van Doren", "Mary Marr"),
    )

    val reeferMadness = film(
        archiveId = "reefer_madness1938",
        title = "Reefer Madness",
        year = 1938,
        runtime = 68,
        genres = listOf("Drama", "Cult"),
        tagline = "One joint. Total ruin. Zero subtlety.",
        synopsis = "A cautionary tale so overheated it turned into a comedy: clean-cut kids, a piano player, and a descent into madness that arrives roughly four minutes after the first puff.",
        score = 3.9,
        streamFile = null,
        cast = listOf("Dorothy Short", "Kenneth Craig"),
    )

    val piedPiper = film(
        archiveId = "The_Pied_Piper_of_Hamelin",
        title = "The Pied Piper of Hamelin",
        year = 1957,
        runtime = 90,
        genres = listOf("Family", "Musical"),
        tagline = "A town refuses to pay. A bill comes due.",
        synopsis = "Hamelin has a rat problem and a mayor with a short memory for promises. The piper keeps his word; the town does not, and the children pay for it.",
        score = 6.4,
        streamFile = null,
        cast = listOf("Van Johnson", "Claude Rains"),
    )

    val tarzan = film(
        archiveId = "tarzans_revenge",
        title = "Tarzan's Revenge",
        year = 1938,
        runtime = 70,
        genres = listOf("Adventure"),
        tagline = "Civilization, meet the jungle.",
        synopsis = "A safari of extremely civilized people arrives with rifles, guides and opinions, and discovers that the jungle has no interest in any of them.",
        score = 4.4,
        streamFile = null,
        cast = listOf("Glenn Morris", "Eleanor Holm"),
    )

    val fastAndFurious = film(
        archiveId = "TheFastandtheFuriousJohnIreland1954goofyrip",
        title = "The Fast and the Furious",
        year = 1955,
        runtime = 73,
        genres = listOf("Action", "Crime"),
        tagline = "Framed, borrowed car, unwilling passenger.",
        synopsis = "A man framed for murder steals a sports car and takes its owner along as a hostage. She spends the whole drive looking for a way to turn the situation around.",
        score = 5.5,
        streamFile = null,
        cast = listOf("John Ireland", "Dorothy Malone"),
    )

    /* ------------------------------------------------------------- series */

    private fun episodeUrl(archiveId: String, path: String): String {
        val encoded = path.split("/").joinToString("/") { segment ->
            java.net.URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        return DL + archiveId + "/" + encoded
    }

    private fun ep(archiveId: String, n: Int, title: String, path: String, runtime: Int = 25) =
        Episode(
            id = "$archiveId-e$n",
            number = n,
            title = title,
            runtimeMinutes = runtime,
            streamUrl = episodeUrl(archiveId, path),
        )

    val greenAcres = Title(
        id = "GreenAcresCompleteSeries",
        title = "Green Acres",
        year = 1965,
        runtimeMinutes = 25,
        genres = listOf("Comedy", "Sitcom"),
        tagline = "Manhattan lawyer, Hooterville farm, one very confused wife.",
        synopsis = "Oliver Douglas gives up a Park Avenue practice for a rundown farm and brings his Hungarian socialite wife Lisa along. Nobody in Hooterville thinks this is a good idea — least of all the pig.",
        posterUrl = IMG + "GreenAcresCompleteSeries",
        backdropUrl = IMG + "GreenAcresCompleteSeries",
        score = 7.2,
        kind = TitleKind.SERIES,
        source = "archive",
        archiveId = "GreenAcresCompleteSeries",
        episodes = listOf(
            ep("GreenAcresCompleteSeries", 1, "Oliver Buys A Farm", "Green Acres Season 1/Green Acres - 001 - Oliver Buys A Farm.mp4"),
            ep("GreenAcresCompleteSeries", 2, "Lisa's First Day on the Farm", "Green Acres Season 1/Green Acres - 002 - Lisa's First Day on the Farm.mp4"),
            ep("GreenAcresCompleteSeries", 3, "The Decorator", "Green Acres Season 1/Green Acres - 003 - The Decorator.mp4"),
            ep("GreenAcresCompleteSeries", 4, "The Best Laid Plans", "Green Acres Season 1/Green Acres - 004 - The Best Laid Plans - (TV Rip).mp4"),
            ep("GreenAcresCompleteSeries", 5, "My Husband, The Rooster Renter", "Green Acres Season 1/Green Acres - 005 - My Husband, The Rooster Renter.mp4"),
            ep("GreenAcresCompleteSeries", 6, "Furniture, Furniture, Who's Got the Furniture", "Green Acres Season 1/Green Acres - 006 - Furniture, Furniture, Who's Got the Furniture.mp4"),
            ep("GreenAcresCompleteSeries", 7, "Neighborliness", "Green Acres Season 1/Green Acres - 007 - Neighborliness - (TV Rip).mp4"),
            ep("GreenAcresCompleteSeries", 8, "Lisa, The Helpmate", "Green Acres Season 1/Green Acres - 008 - Lisa, The Helpmate - (TV Rip).mp4"),
        ),
        cast = listOf("Eddie Albert", "Eva Gabor", "Pat Buttram"),
    )

    val loneRanger = Title(
        id = "theloneranger_201705",
        title = "The Lone Ranger",
        year = 1949,
        runtimeMinutes = 24,
        genres = listOf("Western", "Adventure"),
        tagline = "One survivor. One mask. Sixteen rides.",
        synopsis = "A Texas Ranger is the only man left alive after an ambush. He digs six graves, puts on a mask, and spends the rest of the frontier paying the ambush back — with Tonto riding beside him.",
        posterUrl = IMG + "theloneranger_201705",
        backdropUrl = IMG + "theloneranger_201705",
        score = 7.4,
        kind = TitleKind.SERIES,
        source = "archive",
        archiveId = "theloneranger_201705",
        episodes = listOf(
            ep("theloneranger_201705", 1, "Enter the Lone Ranger", "s01e01_EntertheLoneRanger.mp4", 24),
            ep("theloneranger_201705", 2, "The Lone Ranger Fights On", "s01e02_TheLoneRangerFightsOn.mp4", 24),
            ep("theloneranger_201705", 3, "The Lone Ranger's Triumph", "s01e03TheLoneRangersTriumph.mp4", 24),
            ep("theloneranger_201705", 4, "The Legion of Old Timers", "s01e04_TheLegionofOldTimers.mp4", 24),
            ep("theloneranger_201705", 5, "Rustler's Hideout", "s01e05_RustlersHideout.mp4", 24),
            ep("theloneranger_201705", 6, "War Horse", "s01e06_Warhorse.mp4", 24),
            ep("theloneranger_201705", 7, "Pete and Pedro", "s01e07_PeteandPedro.mp4", 24),
            ep("theloneranger_201705", 8, "The Renegades", "s01e08_TheRenegades.mp4", 24),
        ),
        cast = listOf("Clayton Moore", "Jay Silverheels"),
    )

    val all: List<Title> = listOf(
        greenAcres, loneRanger,
        hisGirlFriday, suddenly, theStranger, mclintock, sita, jungleBook,
        hauntedHill, dressedToKill, brunette, chaplin, utopia, prehistoricWomen,
        reeferMadness, piedPiper, tarzan, fastAndFurious,
    )

    val films: List<Title> get() = all.filter { it.kind == TitleKind.MOVIE }
    val series: List<Title> get() = all.filter { it.kind == TitleKind.SERIES }

    fun byId(id: String): Title? = all.firstOrNull { it.id == id }
}
