# FocusTimer

Minimalistyczna aplikacja na Androida do pracy w skupieniu z odliczaniem czasu w tle i automatyczną obsługą trybu Nie przeszkadzać (DND).

## Główne funkcje

- **Timer w tle:** Ciągłe odliczanie czasu sesji z podglądem na żywo i przyciskiem zatrzymania na pasku powiadomień.
- **Automatyczne DND:** Wyciszenie powiadomień przy starcie sesji i przywrócenie poprzedniego stanu po jej zakończeniu.
- **Reakcja na zmiany systemowe:** Nasłuch stanu DND przez BroadcastReceiver — ręczne wyłączenie trybu w panelu telefonu zatrzymuje sesję.
- **Obsługa uprawnień:** Weryfikacja zgód na powiadomienia (Android 13+) i dostęp do DND z przekierowaniem do ustawień.

## Struktura projektu

```text
com.example.focustimer
├── data/      # Współdzielony stan licznika
├── service/   # Usługa pierwszoplanowa, powiadomienia i odbiornik zmian DND
├── ui/        # Ekrany Jetpack Compose, ViewModel oraz obsługa uprawnień
└── util/      # Funkcje pomocnicze do formatowania czasu
```

## Technologie

Kotlin • Jetpack Compose (Material 3) • StateFlow • Foreground Service (specialUse) • BroadcastReceiver • Min SDK 26
