object Leaderboard {
  def filterByFaction(
      entries: List[LeaderboardCharacter],
      faction: Option[String],
  ): List[LeaderboardCharacter] =
    faction match {
      case Some(expected) => entries.filter(_.faction.equalsIgnoreCase(expected))
      case None => entries
    }

  def formatTable(entries: List[LeaderboardCharacter]): String = {
    if (entries.isEmpty) return "No characters matched the selected filters."

    val headings = List("Character Name", "Class", "Region", "Server", "Role", "Score", "Faction")
    val rows = entries.map { entry =>
      List(
        entry.name,
        entry.characterClass,
        entry.region,
        entry.server,
        entry.role.getOrElse("Unknown"),
        f"${entry.score}%.1f",
        entry.faction,
      )
    }
    val widths = (headings :: rows).transpose.map(_.map(_.length).max)

    def formatRow(row: List[String]): String =
      row.zip(widths).map { case (value, width) => value.padTo(width, ' ') }.mkString("  ")

    (formatRow(headings) :: formatRow(widths.map("-" * _)) :: rows.map(formatRow)).mkString("\n")
  }
}
