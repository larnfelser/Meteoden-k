# Lekce 05 – Tabulka životního cyklu

| Scénář | Můj předpoklad | Skutečnost z Logcatu | Proč se to liší |
|---|-------------|---|---|
| 1. Start aplikace z ikony | onStart -> onCreate -> onResume | onCreate -> onStart -> onResume | Aktivita se musí nejprve vytvořit, až potom zobrazit. |
| 2. Rotace displeje | onPause -> onStop -> onCreate -> onStart -> onResume | onPause -> onStop -> onDestroy -> onCreate -> onStart -> onResume | Při změně orientace se aktivita zničí a znovu vytvoří. |
| 3. Stisk Home | onPause -> onStop -> onDestroy | onPause -> onStop | Aktivita se pouze přesune na pozadí a není zničena. |
| 4. Návrat do aplikace | onRestart -> onStart -> onResume | onRestart -> onStart -> onResume | Předpoklad odpovídá skutečnosti. |
| 5. Stisk Zpět na MainActivity | onPause -> onResume | onPause -> onStop | Aktivita se přesune na pozadí a přestane být viditelná. |
| 6. adb shell am kill na pozadí + návrat | onCreate -> onStart -> onResume | onCreate -> onStart -> onResume | Původní proces byl ukončen, proto se aktivita vytvořila znovu. |