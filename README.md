# Parking BG

Android app za SMS plaćanje parkinga u Beogradu.

## Funkcije

- Čuvanje više registarskih tablica
- Jedan klik na zonu → SMS sa tablicom na kratki broj (9111–9119)
- Produženje parkinga (`*`)
- Opcioni predlog zone po GPS-u (okviran — uvek proveri znak)

## Zone / SMS brojevi

| Zona | Broj |
|------|------|
| Ljubičasta A | 9114 |
| Crvena 1 | 9111 |
| Bela B | 9116 |
| Žuta 2 | 9112 |
| Zelena 3 | 9113 |
| Plava (sat) | 9119 |
| Plava (dan) | 9118 |

## Build

Potrebno: Android Studio (ili SDK + JDK 17).

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Za instalaciju na telefon:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Dozvole

- **SMS** — direktno slanje (ako odbiješ, otvara se Messages sa popunjenom porukom)
- **Lokacija** — samo za dugme „Predloži“

Potrebna je srpska SIM kartica.
