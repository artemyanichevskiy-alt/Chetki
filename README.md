# Prayer Beads / Чётки (Fabric 1.20.1)

Предмет «Чётки» (янтарные, как на фото). Возьми их в руку и **зажми ПКМ** - чётки поднимутся к центру экрана и закрутятся вокруг своей оси с тихими щелчками. Отпустишь - плавно остановятся.

Крафт: верёвка + 3 медовых сота (бесформенный). Также есть во вкладке креатива «Инструменты».
Анимация видна только тебе (клиентская), предмет при этом работает и на сервере.

## Сборка
Нужен JDK 17. Либо запусти GitHub Actions (файл build.yml должен лежать по пути `.github/workflows/build.yml`),
либо локально скопируй gradle wrapper из https://github.com/FabricMC/fabric-example-mod (ветка 1.20) и выполни `./gradlew build`.
Готовый мод: `build/libs/prayerbeads-1.0.0.jar` -> в папку mods вместе с Fabric API 0.92.2+1.20.1.

## Плоская структура (без папок)
Все файлы лежат в корне. build.gradle сам раскладывает ресурсы по нужным папкам внутри jar:
- `prayer_beads.png` -> assets/prayerbeads/textures/item/
- `model_prayer_beads.json` -> assets/prayerbeads/models/item/prayer_beads.json
- `lang_ru_ru.json`, `lang_en_us.json` -> assets/prayerbeads/lang/
- `recipe_prayer_beads.json` -> data/prayerbeads/recipes/prayer_beads.json

## Настройка анимации
Все числа в `BeadsAnim.java`: скорость вращения (`26f * spin`), положение (`translate`), наклон (`rotationDegrees`), частота щелчков (`clickCooldown`).
