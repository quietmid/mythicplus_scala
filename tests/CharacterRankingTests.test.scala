object CharacterRankingTests {
  def main(args: Array[String]): Unit = {
    val json = """{
      "rank": 3,
      "score": 1234.56,
      "character": {
        "name": "Example",
        "realm": {"name": "Example Realm"},
        "region": {"short_name": "EU"},
        "class": {"name": "Death Knight"},
        "spec": {"name": "Frost", "role": "dps"},
        "faction": "horde"
      }
    }"""
    val entry = io.circe.parser.decode[LeaderboardCharacter](json).fold(throw _, identity)
    val alliance = entry.copy(name = "Another", faction = "alliance")
    val entries = List(entry, alliance)
    assert(Leaderboard.filterByFaction(entries, None) == entries)
    assert(Leaderboard.filterByFaction(entries, Some("HORDE")) == List(entry))
    val table = Leaderboard.formatTable(entries)
    assert(table.linesIterator.next().trim.split("\\s{2,}").toList ==
      List("Character Name", "Class", "Region", "Server", "Role", "Score", "Faction"))
    assert(table.contains("Example Realm"))
    assert(table.contains("Death Knight"))
    assert(table.contains("dps"))
    assert(table.contains("1234.6"))
    assert(Leaderboard.formatTable(Nil) == "No characters matched the selected filters.")
    assert(io.circe.parser.decode[LeaderboardCharacter]("""{"rank": 1}""").isLeft)

    for (spec <- List("""{"name": "", "slug": ""}""", """{"role": null}""", "null")) {
      val missingRole = json.replace("""{"name": "Frost", "role": "dps"}""", spec)
      val decoded = io.circe.parser.decode[LeaderboardCharacter](missingRole).fold(throw _, identity)
      assert(Leaderboard.formatTable(List(decoded)).contains("Unknown"))
    }
    val invalidRole = json.replace(""""role": "dps"""", """"role": 42""")
    assert(io.circe.parser.decode[LeaderboardCharacter](invalidRole).isLeft)
    println("Character ranking tests passed.")
  }
}
