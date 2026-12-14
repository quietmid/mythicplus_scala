# Mythic+ Ranking

A small project for learning how to fetch and decode API data with Scala. It recreates some of the Mythic+ leaderboard information I check on Raider.IO. I'm a big Mythic+ fan and was in the top 1% during Midnight Season 1.

The app fetches up to 10 of the highest-scoring characters for a class from the current Mythic+ season and prints a table in the terminal.

## How to Run

Run the app with its default options (Druid, EU, both factions):

```bash
scala-cli run .
```

Choose a class, region, or faction with the available options:

```bash
scala-cli run . -- --class mage --region us --faction alliance
```

- `--class`: `death-knight`, `demon-hunter`, `druid`, `evoker`, `hunter`, `mage`, `monk`, `paladin`, `priest`, `rogue`, `shaman`, `warlock`, or `warrior` (default: `druid`)
- `--region`: `eu`, `us`, `kr`, `tw`, or `all` (default: `eu`)
- `--faction`: `alliance` or `horde` (default: both)
- `--help`: Show usage information

## Verifying 

You can head to [raider.io](https://raiderio.com/mythic-plus-character-rankings/season-mn-2/eu/druid/all) and verify the first ten. 

Depending when you open this, you might have check you are on the right season. This little project pulls the current season. If you are checking it now, the link is currently directed MN Season2

Or you can run the test by using:

```bash
scala-cli run . --test --server=false -M CharacterRankingTests
```

The CharacterRankingTests only tests part of this program, it doesn't make a real api request, it uses Sample JSON and tests the filter functions

