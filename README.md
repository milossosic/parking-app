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

## Predlog zone

1. **Test ulice** — pretraga lokalne Parking Servis liste (~870 ulica iz [pretrage ulica](https://www.parking-servis.co.rs/pretraga-ulica)). Unesi npr. `Nemanjina` i izaberi rezultat.
2. **Predloži GPS** — Geocoder + Nominatim + landmark box; u emulatoru: Extended Controls → Location.

### Test matrica (ulica → zona)

Tabela: [`app/src/test/resources/street_match_matrix.csv`](app/src/test/resources/street_match_matrix.csv)

```bash
./gradlew :app:testDebugUnitTest
```

## Emulator

Ne koristi samo `adb wait-for-device` — to nije boot. Koristi skriptu:

```bash
./scripts/run-emulator.sh
```

Ili ručno:

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"
emulator -avd ParkingBG -gpu swiftshader_indirect -no-snapshot &
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 2; done
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n rs.bg.parking/.MainActivity
```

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
