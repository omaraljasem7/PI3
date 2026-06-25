# XSS Examples

Ein einfacher Webserver der verschiedene XSS Schwachstellen enthält.

## Routen

- [*`GET /`*](http://localhost:8888): Übersicht der XSS-Beispiele
- [*`GET /static/poke-types.html`*](http://localhost:8888/static/poke-types.html): Dom-based XSS ("What's the Type?")
- [*`GET /static/name-to-id.html`*](http://localhost:8888/static/poke-types.html): Dom-based XSS ("What's the Pokemon ID?")
- [*`GET /reflected/:id`*](http://localhost:8888/reflected/133): Reflected XSS ("Pokémon ID Lookup)
- [*`GET /pichu`*](http://localhost:8888/pichu): Stored XSS ("Pichus Gästebuch")
- *`POST /pichu/new-comment`*: Speichert einen neuen Kommentar für Pichus Gästebuch
- *`POST /pichu/login`*: Loggt Pichu mit einem Passwort ein
- *`POST /pichu/logout`*: Loggt Pichu aus


## Verwendung

Sie können den Webserver direkt mit Podman starten. Das notwendige Image wird direkt aus der GitLab-Registry geladen.

```
podman run --rm -p 8888:8888 git-registry.thm.de/praktische-informatik-2/registry/xss-examples:latest
```

Rufen Sie danach http://localhost:8888 in Ihrem Browser auf. Beenden Sie den Server wie gewohnt durch `Ctrl+C`.


## Pichus Gästebuch

Der Webserver enthält [Pichus Gästebuch](http://localhost:8888/pichu). Die Webseite läd ein Bild von Pichu und erlaubt es Gästen nette Kommentare zu Schreiben. Die Namen und Kommentare werden gespeichert und auf der Webseite angezeigt.

Trotz verwendeter Template-Engine ist auf der Webseite eine Stored XSS Attacke möglich (siehe [/src/main/templates/index.hbs](./src/main/resources/templates/index.hbs) in Zeile 19-22).

<details>
<summary>SPOILER!</summary>
Hier reicht es entweder als Namen oder Kommentar einen Script-Tag hinzuzufügen.
Wenn wir gemein sein wollen, können wir z.B. folgendes machen:
<pre>
document.getElementById('me').src='https://img.artpal.com/424512/184-21-5-7-18-44-23m.jpg';
</pre>
</details>
