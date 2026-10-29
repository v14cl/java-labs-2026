# Java Labs 2026

Лабораторні роботи з Java. Номер у загальному списку: **16**.
Для робіт №1 та №7 це **варіант 6**: `((16 - 1) % 10) + 1`.
У роботах №2–4 умови дозволяють самостійно вибрати одне із Simple Tasks.
Hard Tasks не виконуються.

| № | Тема | Обране завдання | Стан |
|---|---|---|---|
| [1](lab01/) | Starter Kit | Варіант 6: просте число з найбільшою кількістю одиниць у двійковому записі | Виконано |
| [2](lab02/) | equals | 2.1: Person, equals/hashCode, JSON, EqualsVerifier | Виконано |
| [3](lab03/) | OOP | 3.1: фігури, MVC, площі, Comparator | Виконано |
| [4](lab04/) | Generics | 4.1: транспорт, пасажири, wildcard, обмеження типів | Виконано |
| [5](lab05/) | I/O Streams | Усі 4 завдання, включно зі збереженням фігур із №3 | Виконано |
| [6](lab06/) | Collections | Англо-український перекладач, HashMap, введення словника | Виконано |
| [7](lab07/) | Lambda | Варіант 6: пошук простого числа через lambda та Stream API | Виконано |
| [8](lab08/) | Parallel | Монте-Карло для π; Middle 1: сума масиву через ForkJoin | Виконано |
| [9](lab09/) | Concurrency, Producer–Consumer | Банківські перекази; два зв'язні кільцеві буфери | Виконано |

Оригінальні PDF усіх дев'яти робіт містяться в [assignments](assignments/).

## Збірка та перевірка

Потрібен **JDK 21 або новіший**; `JAVA_HOME` має вказувати на JDK.
Робота №9 використовує віртуальні потоки Java 21 для одночасного запуску 3000 банківських працівників.
Maven Wrapper завантажує Maven 3.9.9 автоматично; перша збірка потребує інтернету.
В IntelliJ IDEA відкрийте кореневий `pom.xml` як Maven-проєкт і виберіть JDK 21+.

Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd install -DskipTests
```

Linux/macOS:

```sh
./mvnw clean verify
./mvnw install -DskipTests
```

`install` потрібен для окремого запуску №5: вона використовує моделі №3.
Тести запускаються без доступу до зовнішніх сайтів. GitHub Actions виконує `verify` на JDK 21.

## Запуск

Виконуйте команди з кореня репозиторію після збірки (у Linux/macOS замініть `mvnw.cmd` на `./mvnw`):

```powershell
.\mvnw.cmd -q -pl lab01 exec:java "-Dexec.mainClass=edu.java2026.lab01.Main"
.\mvnw.cmd -q -pl lab02 exec:java "-Dexec.mainClass=edu.java2026.lab02.Main"
.\mvnw.cmd -q -pl lab03 exec:java "-Dexec.mainClass=edu.java2026.lab03.Main"
.\mvnw.cmd -q -pl lab04 exec:java "-Dexec.mainClass=edu.java2026.lab04.Main"
.\mvnw.cmd -q -pl lab05 exec:java "-Dexec.mainClass=edu.java2026.lab05.Main"
.\mvnw.cmd -q -pl lab06 exec:java "-Dexec.mainClass=edu.java2026.lab06.Main"
.\mvnw.cmd -q -pl lab07 exec:java "-Dexec.mainClass=edu.java2026.lab07.Main"
.\mvnw.cmd -q -pl lab08 exec:java "-Dexec.mainClass=edu.java2026.lab08.ParallelMonteCarloPi" "-Dexec.args=4"
.\mvnw.cmd -q -pl lab08 exec:java "-Dexec.mainClass=edu.java2026.lab08.ForkJoinArraySum"
.\mvnw.cmd -q -pl lab09 exec:java "-Dexec.mainClass=edu.java2026.lab09.Main"
```

Кожна виконана робота має окремий Maven-модуль, консольну точку входу та JUnit-тести.
У №1–4 використано цикли, масиви та звичайні класи без завдань підвищеної складності.
