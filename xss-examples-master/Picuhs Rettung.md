## Theorie Fragen
1.  Greift das XSS nach der Absicherung noch?
Nein ```<script> ```wird vom Sanitizer entfernt bevor es gespeichert wird.

2. Was können Benutzer noch eingeben?

Normaler Text. HTML-Tags werden entfernt,
JavaScript wird entfernt, CSS wird entfernt.

3. Wann sanitizen — beim Speichern oder bei der Ausgabe?
##### Beim Speichern (was wir hier machen):

- Vorteil: Die Datenbank enthält nur saubere Daten
- Nachteil: Originaldaten sind verloren — man kann die Policy später nicht mehr ändern

##### Bei der Ausgabe:

- Vorteil: Originaldaten bleiben erhalten, Policy kann angepasst werden
- Nachteil: Man muss an jeder Ausgabestelle daran denken
