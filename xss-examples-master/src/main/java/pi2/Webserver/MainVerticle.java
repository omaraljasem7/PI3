package pi2.Webserver;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.SessionHandler;
import io.vertx.ext.web.handler.StaticHandler;
import io.vertx.ext.web.sstore.LocalSessionStore;
import io.vertx.ext.web.templ.handlebars.HandlebarsTemplateEngine;


public class MainVerticle extends VerticleBase {
  private final int PORT = 8888;

  @Override
  public Future<?> start() {
    var router = Router.router(vertx);
    router.route().handler(SessionHandler.create(LocalSessionStore.create(vertx)));

    // Static Content
    router.route("/static/*").handler(StaticHandler.create("public"));

    // Index page for better navigation
    //1. route
    router.get("/").handler(this::index);

    // Routes for Pichus Guestbook
    HandlebarsTemplateEngine engine = HandlebarsTemplateEngine.create(vertx);
    final PichusGuestbook pichuGuestbook = new PichusGuestbook(engine);

    //2. route
    router.get("/pichu").handler(pichuGuestbook::getPichusBlog);

    //3. route
    router.post("/pichu/new-comment")
      .handler(BodyHandler.create())
      .handler(pichuGuestbook::postNewComment);

    //4. route
    router.post("/pichu/login")
      .handler(BodyHandler.create())
      .handler(pichuGuestbook::login);

    //5. route
    router.post("/pichu/logout").handler(pichuGuestbook::logout);

    // Reflected-XSS Example, ignore for homework
    final ReflectedXSS reflected = new ReflectedXSS();

    //6. Route
    router.get("/reflected/:index").handler(reflected::idToName);

    return vertx.createHttpServer()
      .requestHandler(router)
      .listen(PORT).onSuccess(http -> {
        System.out.println("Webserver started: http://localhost:"+PORT);
      });
  }

  private void index(RoutingContext ctx) {
    ctx.response()
    .setStatusCode(200)
    .end(
"""
<!DOCTYPE html>
  <html lang="en">
  <head>
      <meta charset="UTF-8">
      <title>XSS-Examples</title>
      <link rel="stylesheet" href="/static/new.min.css">
  </head>
  <body>
      <header>
          <h1>XSS-Examples</h1>
      </header>
      <h2>DOM-based XSS</h2>
      <ol>
        <li><a href="/static/poke-types.html">What's the Type?</a>
        <li><a href="/static/name-to-id.html">What's the Pokemon ID?</a>
      </ol>

      <h2>Reflected XSS</h2>
      <ol>
        <li><a href="/reflected/133">Pokémon ID Lookup</a>
      </ol>

      <h2>Stored XSS</h2>
      <ol>
        <li><a href="/pichu">Pichu's Gästebuch</a>
      </ol>
  </body>
  </html>
""");
  }

  public static void main(String[] args) {
    Vertx vertx = Vertx.vertx();
    vertx.deployVerticle(new MainVerticle());
  }
}
