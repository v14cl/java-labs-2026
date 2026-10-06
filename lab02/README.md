# Лабораторна 2 — equals

[Умова](../assignments/Task%202%20equals.pdf). Обрано Simple Task **2.1**.

Незмінний клас `Person` містить прізвище, ім'я та вік. Реалізовано `equals`
і узгоджений `hashCode`. `Main` створює особу, серіалізує в JSON через Gson,
десеріалізує та виводить `Equal: true`.

JUnit перевіряє поля, JSON з Unicode і лапками, некоректні дані.
EqualsVerifier перевіряє контракт `equals`/`hashCode`.

Запуск і збірка описані в [головному README](../README.md).
