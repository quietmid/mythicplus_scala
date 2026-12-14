import io.circe.Decoder
import io.circe.parser.decode
import sttp.client3.*
import sttp.model.Uri

case class LeaderboardCharacter(
    name: String,
    characterClass: String,
    region: String,
    server: String,
    role: Option[String],
    score: Double,
    faction: String,
)

object LeaderboardCharacter {
  private case class Specialization(role: Option[String])
  private given Decoder[Specialization] =
    Decoder.instance(_.get[Option[String]]("role").map(Specialization(_)))

  given Decoder[LeaderboardCharacter] = Decoder.instance { cursor =>
    val character = cursor.downField("character")
    for {
      name <- character.get[String]("name")
      characterClass <- character.downField("class").get[String]("name")
      region <- character.downField("region").get[String]("short_name")
      server <- character.downField("realm").get[String]("name")
      specialization <- character.get[Option[Specialization]]("spec")
      score <- cursor.get[Double]("score")
      faction <- character.get[String]("faction")
    } yield LeaderboardCharacter(name, characterClass, region, server, specialization.flatMap(_.role), score, faction)
  }
}

private case class SeasonResponse(season: String)
private object SeasonResponse {
  given Decoder[SeasonResponse] =
    Decoder.instance(_.downField("params").get[String]("season").map(SeasonResponse(_)))
}

private case class RankingsPage(characters: List[LeaderboardCharacter], lastPage: Int)
private object RankingsPage {
  given Decoder[RankingsPage] = Decoder.instance { cursor =>
    val rankings = cursor.downField("rankings")
    for {
      characters <- rankings.get[List[LeaderboardCharacter]]("rankedCharacters")
      lastPage <- rankings.downField("ui").get[Int]("lastPage")
    } yield RankingsPage(characters, lastPage)
  }
}

object RaiderIoClient {
  private val backend = HttpURLConnectionBackend()
  private val PageSize = 100
  private val Limit = 10

  def fetchCharacters(
      characterClass: String,
      region: String,
      faction: Option[String],
  ): List[LeaderboardCharacter] = {
    val seasonUri = Uri
      .unsafeParse("https://raider.io/api/v1/mythic-plus/runs")
      .addParam("region", region)
    val season = fetch[SeasonResponse](seasonUri).season

    val matches = scala.collection.mutable.ListBuffer.empty[LeaderboardCharacter]
    var page = 0
    var lastPage = 0
    while (matches.size < Limit && page <= lastPage) {
      val uri = Uri
        .unsafeParse("https://raider.io/api/mythic-plus/rankings/characters")
        .addParam("region", region)
        .addParam("class", characterClass)
        .addParam("role", "all")
        .addParam("season", season)
        .addParam("page", page.toString)
        .addParam("pageSize", PageSize.toString)
      val response = fetch[RankingsPage](uri)
      matches ++= Leaderboard.filterByFaction(response.characters, faction)
      lastPage = response.lastPage
      page += 1
    }
    matches.take(Limit).toList
  }

  private def fetch[A: Decoder](uri: Uri): A = {
    val response = basicRequest
      .get(uri)
      .response(asStringAlways)
      .send(backend)

    if (!response.code.isSuccess) {
      throw new RuntimeException(
        s"Raider.IO request failed with HTTP ${response.code.code}: ${response.body}",
      )
    }

    decode[A](response.body) match {
      case Right(body) => body
      case Left(error) =>
        throw new RuntimeException(
          s"Could not decode the Raider.IO response: ${error.getMessage}",
          error,
        )
    }
  }
}
