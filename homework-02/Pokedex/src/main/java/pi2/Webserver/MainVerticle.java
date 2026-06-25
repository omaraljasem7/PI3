package pi2.Webserver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.PubSecKeyOptions;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.JWTAuthOptions;
import io.vertx.ext.web.RequestBody;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.CorsHandler;
import io.vertx.ext.web.handler.JWTAuthHandler;
import io.vertx.ext.web.handler.StaticHandler;
import io.vertx.ext.web.templ.handlebars.HandlebarsTemplateEngine;
import io.vertx.ext.web.handler.BodyHandler;

import pi2.Webserver.Pokemon;

public class MainVerticle extends VerticleBase {
  private HandlebarsTemplateEngine engine;
  //JWT
  private JWTAuth jwtAuth;
  private final int PORT = 8888;

  private void handleGetPokedex(RoutingContext ctx) {
    // Prepare the variables for the Handlebars template
    //JsonArray
    JsonArray pokemonArray = new JsonArray();
    for(Pokemon p:Pokemon.GEN1){
      pokemonArray.add(p.toJson());
    }
    Map<String, Object> data = new HashMap<>();
    //data.put("gen1", Pokemon.GEN1);
    data.put("gen1",pokemonArray);
    /*
    alternative : if the path does not work
    "/home/omar/Desktop/HA2/exercises-sose-2026/homework-02/Pokedex/templates/pokedex.hbs" as
    absolute path
     */
    engine.render(data, "templates/pokedex.hbs")
      .onComplete(res -> {
      if (res.succeeded()) {
        ctx.response()
            .putHeader("content-type", "text/html; charset=utf-8")
            .setStatusCode(200)
            .end(res.result());
      } else {
        ctx.fail(res.cause());
      }
    });
  }
  private void handleGetPokedexDetail(RoutingContext ctx) {
    String idParam=ctx.pathParam("id");
    int id = 0;
    try{
      id = Integer.parseInt(idParam);
    }catch (NumberFormatException e){
      ctx.response().setStatusCode(400).end("ID exception " + idParam);
    }
    if(id < 1 || id > 151){
      ctx.response().setStatusCode(404).end("no Pokemon with Id"+ id);
    }
    Pokemon pokemon = Pokemon.GEN1[id - 1];
    Map<String,Object> data= new HashMap<>();
    data.put("pokemon",pokemon.toJson());
    // render the detail.hbs
    engine.render(data, "templates/detail.hbs")
      .onComplete(res -> {
        if (res.succeeded()) {
          ctx.response()
            .putHeader("content-type", "text/html; charset=utf-8")
            .setStatusCode(200)
            .end(res.result());
        } else {
          ctx.fail(res.cause());
        }
      });
  }

  // REST API
  private void handleGetAllPokemon(RoutingContext ctx){
    // filter after type
    List<String> query = ctx.queryParam("type");

    String typeQuery = query.isEmpty() ? null : query.get(0);
    JsonArray jsonArray=new JsonArray();
    for (Pokemon p:Pokemon.GEN1) {
      // check for the filter
      if(typeQuery==null || typeQuery.isEmpty() || p.getType().toLowerCase().contains(typeQuery.toLowerCase())) {
        jsonArray.add(p.toJson());
      }
    }
    ctx.response()
      .putHeader("Content-Type","application/json")
      .setStatusCode(200)
      .end(jsonArray.encode());
  }
  //Get By Id
  private void handleGetPokemonById(RoutingContext ctx){
    String idParam = ctx.pathParam("id");
    int id=0;
    try{
      id = Integer.parseInt(idParam);
    }catch (NumberFormatException e){
      ctx.response().setStatusCode(400)
        .end("Check ID " + idParam);
    }
    if(id <1 || id > 151){
      ctx.response().setStatusCode(404).end("No Pokemon with id: " + id);
      return;
    }
    Pokemon pokemon = Pokemon.GEN1[id - 1];
    ctx.response()
      .putHeader("Content-Type","application/json")
      .setStatusCode(200)
      .end(pokemon.toJson().encode());

  }
  //Put
  private void handlePutPokemon(RoutingContext ctx){
    String idParam = ctx.pathParam("id");
    int id=0;
    try{
      id = Integer.parseInt(idParam);
    }catch (NumberFormatException e){
      ctx.response().setStatusCode(400)
        .end("Check ID " + idParam);
    }
    if(id <1 || id > 151){
      ctx.response().setStatusCode(404).end("No Pokemon with id: " + id);
      return;
    }
    // read the body , JsonObject
    JsonObject body = ctx.body().asJsonObject();
    // body should not be null , name != null, type != null, desc !=null
    // if one of them null -> no put

    if(body == null || body.getString("name")==null ||
    body.getString("type")==null || body.getString("description") ==null) {
      ctx.response().setStatusCode(400).end("PUT needs all fields name, type , description");
    }
    // otherwise fetch the pokemons array , update the fields and send it as response as JsonObject
    Pokemon pokemon = Pokemon.GEN1[id - 1];
    pokemon.setName(body.getString("name")); // update name
    pokemon.setType(body.getString("type"));// update type
    pokemon.setDescription(body.getString("description"));
    ctx.response()
      .putHeader("Content-Type","application/json")
      .setStatusCode(200)
      .end(pokemon.toJson().encode());

  }
  //Patch
  private void handlePatchPokemon(RoutingContext ctx){
    String pathParam = ctx.pathParam("id");
    int id=0;
    try{
       id = Integer.parseInt(pathParam);
    }
    catch (NumberFormatException e){
      ctx.response().setStatusCode(400).end("invalid id "  +id);
    }
    if (id < 1 || id > Pokemon.GEN1.length){
      ctx.response().setStatusCode(404).end("no Pokemon with id = " + id);
    }
    Pokemon pokemon = Pokemon.GEN1[id - 1];
    // only if name != NULL update
    // only if desc != NULL update
    //only if type != NULL update


    // the body that has been sent by the patch request
    JsonObject body = ctx.body().asJsonObject();
    if(body.getString("name") != null){
      pokemon.setName(body.getString("name"));
    }
    if(body.getString("type") != null){
      pokemon.setType(body.getString("type"));
    }
    if (body.getString("description") != null ){
      pokemon.setDescription(body.getString("description"));
    }
    ctx.response()
      .putHeader("Content-Type","application/json")
      .setStatusCode(200)
      .end(pokemon.toJson().encode());
  }
  private void handleGetEvoli(RoutingContext ctx){

    Pokemon pokemon = Pokemon.GEN1[132];
    Map<String,Object> data= new HashMap<>();
    data.put("pokemon",pokemon.toJson());
    // render the detail.hbs
    engine.render(data, "templates/detail.hbs")
      .onComplete(res -> {
        if (res.succeeded()) {
          ctx.response()
            .putHeader("content-type", "text/html; charset=utf-8")
            .setStatusCode(200)
            .end(res.result());
        } else {
          ctx.fail(res.cause());
        }
      });

  }


  // handleLogin
  private void handleLogin(RoutingContext ctx){

    JsonObject body = ctx.body().asJsonObject();
    if (body == null ){
      ctx.response().setStatusCode(400).end("No Body");
      return;
    }
    String username = body.getString("username");
    String password = body.getString("password");
    if("Ash".equals(username) && "SuperSecret".equals(password)){
      String token = jwtAuth.generateToken(
        new JsonObject().put("sub",username));
      ctx.response()
        .putHeader("Content-Type","application/json")
        .setStatusCode(200)
        .end(new JsonObject().put("token",token).encode());
    }
    else{
      ctx.response()
        .setStatusCode(400)
        .end("false Login-Data");
    }

  }


  @Override
  public Future<?> start() {
    var router = Router.router(vertx);
    engine = HandlebarsTemplateEngine.create(vertx);
    //JWT Provider
    // RICHTIG -- Ergebnis wird in jwtAuth gespeichert
    jwtAuth = JWTAuth.create(vertx, new JWTAuthOptions()
      .addPubSecKey(new PubSecKeyOptions()
        .setAlgorithm("HS256")
        .setBuffer("pokedex-secret-key-2026")));


    //CORS HANDLER
    CorsHandler corsHandler =
      CorsHandler.create()
        .addOrigin("*")
          .allowedMethod(HttpMethod.GET);
    router.route().handler(corsHandler);

    // for PUT PATCH
    router.route().handler(BodyHandler.create());

    router.get("/pokedex").handler(this::handleGetPokedex);
    router.get("/pokedex/:id").handler(this::handleGetPokedexDetail);
    router.get("/static/*").handler(StaticHandler.create("public"));


    // REST API
    //1
    router.get("/api/v1/pokemon").handler(this::handleGetAllPokemon);
    //2 GET By Id
    router.get("/api/v1/pokemon/:id").handler(this::handleGetPokemonById);
//    //3 PUT By Id
//    router.put("/api/v1/pokemon/:id").handler(this::handlePutPokemon);
//    //4 Patch By Id
//    router.patch("/api/v1/pokemon/:id").handler(this::handlePatchPokemon);

    // PUT & PATCH for JWT
    JWTAuthHandler  jwtAuthHandler=JWTAuthHandler.create(jwtAuth);
    router.put("/api/v1/pokemon/:id").handler(jwtAuthHandler).handler(this::handlePutPokemon);
    router.patch("/api/v1/pokemon/:id").handler(jwtAuthHandler).handler(this::handlePatchPokemon);

    router.get("/evoli").handler(this::handleGetEvoli);

    //login
    router.post("/login").handler(this::handleLogin);

    //test to check if the MainVerticle works
    router.get("/").handler(context->{
      context.response().end("Home Test");
    });





    return vertx.createHttpServer()
        .requestHandler(router)
        .listen(PORT).onSuccess(http -> {
          System.out.println("Webserver started: http://localhost:" + PORT);
        });
  }



  public static void main(String[] args) {
    Vertx vertx = Vertx.vertx();
    vertx.deployVerticle(new MainVerticle());

  }
}
