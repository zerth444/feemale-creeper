# Feemale Creeper

A Forge mod for Minecraft 1.20.1 by Zerth. Adds a slightly smaller pink creeper with a weaker explosion and a chance to drop a poppy. Includes English and Russian translations.

![Розовый крипер в обычном мире Minecraft](docs/feemale-creeper.png)

## Установка

Скачайте [feemale-creeper-1.0.5.jar](https://github.com/zerth444/feemale-creeper/releases/download/v1.0.5/feemale-creeper-1.0.5.jar) и положите его в папку `mods` Minecraft 1.20.1 с Forge 47.x. Для игры на выделенном сервере установите JAR и на сервер, и на клиенты. Яйцо призыва находится рядом с яйцом обычного крипера во вкладке яиц призыва. Команда для проверки — `/summon feemale_creeper:female_creeper`.

## Настройки

Forge создаёт файл `config/feemale_creeper-common.toml` при первом запуске. Для одиночной игры меняйте файл клиента, для выделенного сервера — файл сервера. Перезапустите игру или сервер после правок. Параметр здоровья применяется к новым мобам.

При обновлении с версии 1.0.0 Forge сохраняет ранее записанное значение `scale`. Чтобы применить новый размер к существующей установке, задайте `scale = 0.9`.

| Параметр | По умолчанию | Что меняет |
|---|---:|---|
| `spawning.enabled` | `true` | Естественный спавн в биомах обычного мира, где есть обычные криперы |
| `spawning.weight` | `12` | Вес в таблице спавна монстров. Типичный вес эндермена — 10 |
| `spawning.minGroupSize` | `1` | Минимальный размер группы |
| `spawning.maxGroupSize` | `4` | Максимальный размер группы |
| `creeper.maxHealth` | `16.0` | Максимальное здоровье в HP, по два HP на сердце |
| `creeper.scale` | `0.90` | Масштаб модели и хитбокса |
| `creeper.explosionPower` | `2.5` | Сила взрыва. У заряженного крипера удваивается |
| `creeper.poppyChance` | `0.5` | Вероятность выпадения одного мака при смерти, от 0 до 1 |

## Сборка

С Java 17 запустите `gradlew.bat build` на Windows или `./gradlew build` на Linux/macOS. JAR появится в `build/libs`.

Лицензия MIT.
