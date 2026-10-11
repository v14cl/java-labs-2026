# Лабораторна 4 — Generics

[Умова](../assignments/Task%204%20Generics.pdf). Обрано Simple Task **4.1**.

`Passenger` — базовий пасажир; `Firefighter` та `PoliceOfficer` — його нащадки.
`Vehicle<T extends Passenger>` зберігає місткість і список пасажирів:

| Транспорт | Тип пасажирів |
|---|---|
| Bus, Taxi | Passenger та всі нащадки |
| FireEngine | Firefighter |
| PoliceCar | PoliceOfficer |

Обмеження реалізовані параметрами типів: посадка звичайного пасажира у
`FireEngine` або `PoliceCar` не компілюється. Переповнення викликає
`IllegalStateException`, висадка відсутнього пасажира — `IllegalArgumentException`.
Є перевірки повторної посадки, null і додатної місткості.

`Road` використовує `List<Vehicle<? extends Passenger>>` та рахує актуальну
кількість пасажирів усіх транспортних засобів. Демонстрація виводить `5`.
Модульні тести перевіряють усі види транспорту та винятки.

Запуск і збірка описані в [головному README](../README.md).
