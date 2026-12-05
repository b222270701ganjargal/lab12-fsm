# Lab 12 - Model-Based Testing

- Оюутан: Г.Ганжаргал
- Оюутны код: B222270701
- Хичээл: F.CSA313

## Java болон Maven хувилбар

### java -version

~~~text
openjdk version "17.0.8.1" 2023-08-24
OpenJDK Runtime Environment Temurin-17.0.8.1+1
OpenJDK 64-Bit Server VM Temurin-17.0.8.1+1
~~~
### mvn -version

~~~text
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: C:\tools\apache-maven-3.10.0-bin\apache-maven-3.10.0
Java version: 17.0.8.1, vendor: Eclipse Adoptium, runtime: C:\Users\gnjaa\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.8.101-hotspot
Default locale: en_US, platform encoding: Cp1252, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"

~~~


# Gumball Machine — FSM Diagram

```mermaid
stateDiagram-v2
    [*] --> IDLE : stock > 0
    [*] --> SOLD_OUT : stock == 0

    IDLE --> READY : insertCoin / true
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false

    READY --> READY : insertCoin / false
    READY --> IDLE : ejectCoin / true
    READY --> IDLE : turnCrank [stock remains] / true
    READY --> SOLD_OUT : turnCrank [stock becomes 0] / true

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false

    IDLE --> IDLE : refill(n > 0)
    READY --> READY : refill(n > 0)
    SOLD_OUT --> IDLE : refill(n > 0) / true
```

## Хэсэг B — FSM шилжилтийн JUnit тест

GumballMachine-ийн 13 шилжилтийг JUnit 5 ашиглан шалгав.

| ID | Эх төлөв | Үйлдэл | Дараагийн төлөв | Буцах утга | Тестийн нэр |
|---|---|---|---|---|---|
| T01 | IDLE | insertCoin | READY | true | idle_insertCoin |
| T02 | IDLE | ejectCoin | IDLE | false | idle_ejectCoin |
| T03 | IDLE | turnCrank | IDLE | false | idle_turnCrank |
| T04 | READY | insertCoin | READY | false | ready_insertCoin |
| T05 | READY | ejectCoin | IDLE | true | ready_ejectCoin |
| T06 | READY | turnCrank (нөөц үлдэнэ) | IDLE | true | ready_turnCrank_stockRemains |
| T07 | READY | turnCrank (сүүлийн бохь) | SOLD_OUT | true | ready_turnCrank_lastGumball |
| T08 | SOLD_OUT | insertCoin | SOLD_OUT | false | soldOut_insertCoin |
| T09 | SOLD_OUT | ejectCoin | SOLD_OUT | false | soldOut_ejectCoin |
| T10 | SOLD_OUT | turnCrank | SOLD_OUT | false | soldOut_turnCrank |
| T11 | IDLE | refill(n > 0) | IDLE | true | idle_refill |
| T12 | READY | refill(n > 0) | READY | true | ready_refill |
| T13 | SOLD_OUT | refill(n > 0) | IDLE | true | soldOut_refill |

### Туршилтын үр дүн

- Tests run: 13
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven: BUILD SUCCESS
- Нотолгоо: `results/mvn-test-B.txt`

Бүх 13 шилжилтийн тест амжилттай ажилласан.


## Хэсэг C — Mini Model Checker

ExplorerTest.java ашиглан 0–5 гүнтэй үйлдлийн дарааллуудыг шалгав.

### Invariants

- I1: gumballs >= 0
- I2: SOLD_OUT төлөвт байх нь gumballs == 0 байхтай эквивалент.
- I3: hasCoin() == true байх нь READY төлөвт байхтай эквивалент.

### Засварын өмнөх үр дүн

- TOTAL SEQUENCES: 4095
- VIOLATIONS: 196
- SHORTEST COUNTEREXAMPLE: insertCoin -> turnCrank
- Initial gumballs: 1
- Broken invariant: I3
- State: SOLD_OUT
- hasCoin: true
- gumballs: 0

Нотолгоо: `results/checker-bug.txt`

## Хэсэг D — Regression test and bug fix

### D1 — RED

Илэрсэн хамгийн богино counterexample-ийг regression тест болгон нэмсэн.

Үйлдлийн дараалал: insertCoin -> turnCrank

Сүүлийн бохь гарсны дараа SOLD_OUT төлөвт шилжих үед
hasCoin утга true хэвээр үлдэж, I3 invariant зөрчигдсөн.

Нотолгоо: `results/mvn-test-regression-red.txt`

### D2 — GREEN

GumballMachine.java файлын turnCrank() методод
SOLD_OUT төлөвт шилжихийн өмнө hasCoin утгыг false болгосон.

```diff
 } else {
+    hasCoin = false;
     state = State.SOLD_OUT;
 }
```

### Засварын дараах үр дүн

| Үзүүлэлт | Өмнө | Дараа |
|---|---:|---:|
| Total sequences | 4095 | 4095 |
| Violations | 196 | 0 |
| Shortest counterexample | insertCoin -> turnCrank | null |

Нотолгоо:

- `results/mvn-test-regression-green.txt`
- `results/checker-clean.txt`
- `results/mvn-test-final.txt`

## Эцсийн туршилтын үр дүн

- Tests run: 15
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven: BUILD SUCCESS

## Дүгнэлт

FSM загварын 13 шилжилтийг JUnit тестээр шалгасан.
Mini Model Checker ашиглан 4095 үйлдлийн дарааллыг шалгаж,
I3 invariant-ийн 196 зөрчлийг илрүүлсэн.

Regression тест нэмж, алдааг нэг мөр кодоор засварласан.
Засварын дараа бүх 15 тест амжилттай ажиллаж,
гүн 5-д зөрчилгүй болсон.

