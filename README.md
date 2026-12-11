# ChatCooldown

Plugin Spigot/Paper (1.20.4+, Java 17) dodający cooldown na czat (domyślnie 3 sekundy).
Gracz piszący za szybko dostaje: `Poczekaj jeszcze X sek. przed wyslaniem wiadomosci!`

## Budowanie

```
mvn package
```

Plik `target/ChatCooldown-1.0.jar` wrzuć do folderu `plugins` na serwerze.

## Konfiguracja (`config.yml`)

- `cooldown-seconds` - czas cooldownu (domyślnie 3)
- `message` - treść komunikatu, `{time}` = pozostały czas
- `bypass-permission` - permisja pomijająca cooldown (`chatcooldown.bypass`)

## Komendy i permisje

- `/chatcooldown` - przeładowanie configu (`chatcooldown.reload`)
- `chatcooldown.bypass` - brak cooldownu (domyślnie OP)
