package pi2.Webserver;

import java.util.LinkedList;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.templ.handlebars.HandlebarsTemplateEngine;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

// Data structures to store comments
record Comments (String name, String comment) {}

public class PichusGuestbook {
  private HandlebarsTemplateEngine engine;
  private final String ADMIN_PASSWORD = "123456";

  //sanitizer object to prevent the XSS-Attacks
  private final PolicyFactory sanitizer = new HtmlPolicyBuilder().toFactory();
  private LinkedList<Comments> comments = new LinkedList<>();

  public PichusGuestbook(HandlebarsTemplateEngine engine) {
    this.engine = engine;

    // Start with one comment
    comments.add(new Comments("Eevee", "Pichu is the best!"));
  }

  void getPichusBlog(RoutingContext ctx) {
    // Check session data
    var isAdmin = ctx.session().get("usertype");

    JsonObject context = new JsonObject()
      .put("isAdmin", "admin".equals(isAdmin))
      .put("comments", comments);

    engine.render(context, "templates/index.hbs")
      .onSuccess( buffer -> {
        ctx.response()
          .setStatusCode(200)
          .putHeader("Content-Type", "text/html")
          .end(buffer);
      })
      .onFailure(err -> ctx.fail(500, err));

  }

  void postNewComment(RoutingContext ctx) {
    //without sanitization
    String name = (ctx.request().getFormAttribute("name"));
    String comment = (ctx.request().getFormAttribute("comment"));
    
    // sanitization to prevent the XSS-Attacks
//    String name = sanitizer.sanitize(ctx.request().getFormAttribute("name"));
//    String comment = sanitizer.sanitize(ctx.request().getFormAttribute("comment"));

    if (name == null || name.isBlank() || comment == null || comment.isBlank()) {
      // Problem with comment
      JsonObject context = new JsonObject()
        .put("notice", "❤ Upsi! Both name and comment are required. ❤");

      engine.render(context, "templates/notice.hbs")
        .onSuccess(buffer -> {
          ctx.response()
            .setStatusCode(400)
            .putHeader("Content-Type", "text/html")
            .end(buffer);
        })
        .onFailure(err -> ctx.fail(500, err));

    } else {
      // All good. Right? Right?!
      comments.add(new Comments(name, comment));

      JsonObject context = new JsonObject()
        .put("notice", "❤ Thank you for your comment! ❤");

      engine.render(context, "templates/notice.hbs")
        .onSuccess(buffer -> {
          ctx.response()
            .setStatusCode(200)
            .putHeader("Content-Type", "text/html")
            .end(buffer);
        })
        .onFailure(err -> ctx.fail(500, err));
;
    }
  }

  void login(RoutingContext ctx) {
    String password = ctx.request().getFormAttribute("password");
    if (ADMIN_PASSWORD.equals(password)) {
      // Save session-data (for the session-id of the request)
      ctx.session().put("usertype", "admin");
      // Forward to main page
      ctx.redirect("/pichu");
    } else {
      ctx.fail(401);
    }
  }

  void logout(RoutingContext ctx) {
    ctx.session().destroy();
    ctx.redirect("/pichu");
  }
}
