# Cookie Collector

Ein einfacher Webserver der Cookies als Query-Parameter empfängt und diese in einer Liste ausgibt.

## Routen

- *`GET /`:* Gibt alle gestohlenen Cookies als Text aus
- *`GET /steal?cookie=COOKIE`:* Empfängt ein Cookie als Query-Parameter und speichert es.

## Verwendung

Sie können den Webserver direkt mit Podman starten. Das notwendige Image wird direkt aus der GitLab-Registry geladen.

```
podman run --rm -p 1337:8888 git-registry.thm.de/praktische-informatik-2/registry/cookie-collector:latest
```

Rufen Sie danach http://localhost:1337 in Ihrem Browser auf. Beenden Sie den Server wie gewohnt durch `Ctrl+C`.
