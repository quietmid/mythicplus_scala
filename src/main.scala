import java.util.Locale

object Main {
  private case class Options(
      characterClass: String = "druid",
      region: String = "eu",
      faction: Option[String] = None,
  )

  private val ValidClasses = Set(
    "death-knight", "demon-hunter", "druid", "evoker", "hunter", "mage",
    "monk", "paladin", "priest", "rogue", "shaman", "warlock", "warrior",
  )
  private val ValidRegions = Set("all", "eu", "us", "kr", "tw")
  private val ValidFactions = Set("alliance", "horde")
  private val Usage =
    """Usage: scala-cli run . -- [--class <class>] [--region <region>] [--faction <alliance|horde>]
      |
      |Options:
      |  --class    Character class options are death-knight, demon-hunter, druid, evoker, hunter, mage, monk, paladin, priest, rogue, shaman, warlock, warrior (default: druid)
      |  --region   Region: eu, us, kr, tw, or all regions (default: eu)
      |  --faction  alliance or horde (default: both)
      |  --help     Show this help message
      |
      |Lists up to 10 highest-scoring characters in the current Mythic+ season.
      |Role is the character's currently reported specialization role, or Unknown if unavailable.
      |""".stripMargin

  def main(args: Array[String]): Unit = {
    try {
      parseArgs(args) match {
        case None => println(Usage)
        case Some(options) =>
          val characters =
            RaiderIoClient.fetchCharacters(options.characterClass, options.region, options.faction)
          if (characters.size < 10) {
            Console.err.println(s"Found only ${characters.size} matching characters.")
          }
          println(Leaderboard.formatTable(characters))
      }
    } catch {
      case error: IllegalArgumentException =>
        Console.err.println(s"Error: ${error.getMessage}\n\n$Usage")
        sys.exit(2)
      case error: RuntimeException =>
        Console.err.println(s"Error: ${error.getMessage}")
        sys.exit(1)
    }
  }

  private def parseArgs(args: Array[String]): Option[Options] = {
    def normalized(value: String): String = value.trim.toLowerCase(Locale.ROOT)

    @annotation.tailrec
    def loop(remaining: List[String], options: Options): Option[Options] =
      remaining match {
        case Nil => Some(options)
        case ("--help" | "-h") :: _ => None
        case ("--class" | "--region" | "--faction") :: Nil =>
          throw new IllegalArgumentException(s"Missing value for ${remaining.head}")
        case ("--class" | "--region" | "--faction") :: value :: _ if value.startsWith("--") =>
          throw new IllegalArgumentException(s"Missing value for ${remaining.head}")
        case "--class" :: value :: tail =>
          val characterClass = normalized(value)
          if (!ValidClasses(characterClass))
            throw new IllegalArgumentException(s"Invalid class '$value'. Valid classes: ${ValidClasses.toList.sorted.mkString(", ")}")
          loop(tail, options.copy(characterClass = characterClass))
        case "--region" :: value :: tail =>
          val region = normalized(value)
          if (!ValidRegions(region))
            throw new IllegalArgumentException(s"Invalid region '$value'. Expected eu, us, kr, tw, or all.")
          loop(tail, options.copy(region = if (region == "all") "world" else region))
        case "--faction" :: value :: tail =>
          val faction = normalized(value)
          if (!ValidFactions(faction))
            throw new IllegalArgumentException(s"Invalid faction '$value'. Expected alliance or horde.")
          loop(tail, options.copy(faction = Some(faction)))
        case unknown :: _ =>
          throw new IllegalArgumentException(s"Unknown argument '$unknown'")
      }

    loop(args.toList, Options())
  }
}
