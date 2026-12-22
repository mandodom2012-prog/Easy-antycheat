# EasyAntiCheat

Prosty plugin antycheat dla Paper 1.21.11.

## Funkcje
- Blokuje wlaczanie latania graczom bez OP (Creative i Spectator pozostaja bez zmian).
- Wykrywa bardzo duze skoki pozycji oraz podejrzana predkosc ruchu.
- Cofniecie podejrzanego ruchu i alert w konsoli.
- Nie traktuje teleportow wywolanych przez serwer/pluginy jako cheatu.
- Pomija typowe sytuacje specjalnego ruchu: pojazdy, elytra, plywanie, wode, wspinanie, riptide i wybrane efekty.

## Wymagania
- Java 21
- Paper 1.21.11

## Budowanie
Uruchom w katalogu projektu: `gradle build`

Gotowy JAR znajdziesz w `build/libs/Easy-antycheat-1.0.0.jar`.

## Instalacja
Wrzuc JAR do folderu `plugins` serwera Paper i uruchom serwer. Ustawienia sa w `plugins/EasyAntiCheat/config.yml`.

## Uwaga
To lekki system podstawowych kontroli, a nie pelny antycheat. Progi moga wymagac dostrojenia do opoznien, knockbacku i mechanik serwera.
