# Практика 1. Вариант 3

Для запуска нужна Java 17.

Windows:
```bat
gradlew.bat test
gradlew.bat run
```

Linux:
```bash
./gradlew test
./gradlew run
```

Программа читает fakePlayersDirty.csv и выводит результаты в консоль.

Графики сохраняются в build/reports/charts:
- transfer-distribution.png - гистограмма стоимости игроков
- transfer-by-position.png - разброс стоимости по позициям
