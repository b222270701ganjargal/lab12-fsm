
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
