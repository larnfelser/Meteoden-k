# Dekompilační protokol – lekce 04

## Tabulka konstrukcí

| Konstrukce v Kotlinu | Generovaný člen v Javě | Počet řádků v Javě |
|---|---|---|
| data class Zapis | getMesto(), getTeplota(), getPoznamka(), component1(), component2(), component3(), copy(), copy$default(), equals(), hashCode(), toString() | cca 80 |
| object Prevody | static final Prevody INSTANCE, static final double ABSOLUTNI_NULA, private Prevody(), double naFahrenheita(double) | cca 12 |
| Rozšiřující funkce | static final double zaokrouhlenoNaDesetiny(double) | cca 3 |
| Funkce s lambdou | static final double prumer(List, Function1) | cca 18 |
| suspend funkce | static final Object nactiPoZdrzeni(List, Continuation) | cca 45 |

## Odpovědi na otázky

### 1. Metody třídy Zapis
Třída Zapis obsahuje 11 metod a 2 konstruktory.
Data class automaticky generuje gettery, component1–3(),
copy(), copy$default(), equals(), hashCode() a toString().

### 2. Dodatečný konstruktor
Druhý konstruktor vznikl kvůli výchozí hodnotě
parametru poznamka. Bitová maska určuje použití
výchozí hodnoty a DefaultConstructorMarker
odlišuje generovaný konstruktor od původního.

### 3. Rozšiřující funkce
Prvním parametrem je hodnota typu double, nad kterou
se funkce volá. Funkce není polymorfní, protože je
přeložena jako statická metoda a vybírá se při kompilaci.

### 4. Funkce s lambdou
Druhý parametr má typ Function1.
Lambda se volá pomocí metody invoke().

### 5. Suspend funkce
Návratový typ se změnil z List na Object
a přibyl parametr Continuation. Switch umožňuje
pozastavení funkce a její následné pokračování
pomocí stavového automatu.