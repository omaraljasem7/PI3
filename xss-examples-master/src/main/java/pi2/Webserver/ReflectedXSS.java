package pi2.Webserver;

import io.vertx.ext.web.RoutingContext;

// Ignore this for homework-03
public class ReflectedXSS {
    private final String[] POKEMON = {
    "Bisasam", "Bisaknosp", "Bisaflor", "Glumanda", "Glutexo", "Glurak", "Schiggy", "Schillok", "Turtok", "Raupy",
    "Safcon", "Smettbo", "Hornliu", "Kokuna", "Bibor", "Taubsi", "Tauboga", "Tauboss", "Rattfratz", "Rattikarl",
    "Habitak", "Ibitak", "Rettan", "Arbok", "Pikachu", "Raichu", "Sandan", "Sandamer", "Nidoran♀", "Nidorina",
    "Nidoqueen", "Nidoran♂", "Nidorino", "Nidoking", "Piepi", "Pixi", "Vulpix", "Vulnona", "Pummeluff", "Knuddeluff",
    "Zubat", "Golbat", "Myrapla", "Duflor", "Giflor", "Paras", "Parasek", "Bluzuk", "Omot", "Digda", "Digdri",
    "Mauzi", "Snobilikat", "Enton", "Entoron", "Menki", "Rasaff", "Fukano", "Arkani", "Quapsel", "Quaputzi",
    "Quappo", "Abra", "Kadabra", "Simsala", "Machollo", "Maschock", "Machomei", "Knofensa", "Ultrigaria", "Sarzenia",
    "Tentacha", "Tentoxa", "Kleinstein", "Georok", "Geowaz", "Ponita", "Gallopa", "Flegmon", "Lahmus", "Magnetilo",
    "Magneton", "Porenta", "Dodu", "Dodri", "Jurob", "Jugong", "Sleima", "Sleimok", "Muschas", "Austos", "Nebulak",
    "Alpollo", "Gengar", "Onix", "Traumato", "Hypno", "Krabby", "Kingler", "Voltobal", "Lektrobal", "Owei", "Kokowei",
    "Tragosso", "Knogga", "Kicklee", "Nockchan", "Schlurp", "Smogon", "Smogmog", "Rihorn", "Rizeros", "Chaneira",
    "Tangela", "Kangama", "Seeper", "Seemon", "Goldini", "Golking", "Sterndu", "Starmie", "Pantimos", "Sichlor",
    "Rossana", "Elektek", "Magmar", "Pinsir", "Tauros", "Karpador", "Garados", "Lapras", "Ditto", "Evoli", "Aquana",
    "Blitza", "Flamara", "Porygon", "Amonitas", "Amoroso", "Kabuto", "Kabutops", "Aerodactyl", "Relaxo", "Arktos",
    "Zapdos", "Lavados", "Dratini", "Dragonir", "Dragoran", "Mewtu", "Mew"
  };

  private final String HEADER = """
  <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Pokemon ID Lookup</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@exampledev/new.css@1.1.3/new.min.css">
    </head>
    <body>
        <header>
            <h1>Pokemon ID Lookup</h1>
        </header>
        <main>
          <h2>Pokemon Name</h2>
          <p>
  """;
  private final String FOOTER = "</p></main></body></html>";

  /**
   * This is route has a XSS problem.
   */
  void idToName(RoutingContext ctx) {
    String pokemonID = ctx.pathParam("index");
    String pokemonName = "Invalid Pokemon: " + pokemonID;

    // Search for the pokemon name from the given ID
    // If it is not a valid ID, we keep the initial text: "Invalid Pokemon: ..."
    if (pokemonID != null) {
      try {
        int pokemonIDInt = Integer.parseInt(pokemonID) - 1;
        if (pokemonIDInt >= 0 && pokemonIDInt < POKEMON.length) {
          pokemonName = POKEMON[pokemonIDInt];
        }
      } catch (Exception e) {
      }
    }

    ctx.response()
      .putHeader("content-type", "text/html")
      .setStatusCode(200)
      .end(HEADER + pokemonName + FOOTER);
  }
}
