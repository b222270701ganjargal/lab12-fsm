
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
