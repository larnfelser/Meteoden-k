# Lekce 07 – Debug

| Chyba | Příčina | Oprava |
|---|---|---|
| A – Textové pole | Proměnná neuchovává stav při rekompozici. | remember a mutableStateOf |
| B – Modifikátory | Nesprávné pořadí padding a background. | Background před padding. |
| C – Klíče seznamu | Stav položek se při mazání může přesunout. | Přidání jedinečného key do items(). |
| D – Textové zdroje | Texty jsou napsané přímo v kódu. | Přesun do strings.xml a použití stringResource. |