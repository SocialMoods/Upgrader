# Upgrader

**Русский** / [English](readme.en.md)

**Колесо апгрейда монет для Minecraft Bedrock.** Выберите ставку, задайте шанс выигрыша и запустите колесо.

<p align="center">
  <img src="img/img.png" alt="Колесо апгрейда монет" width="560">
</p>

## Быстрый старт

1. Установите Upgrader, EconomyAPI и FormConstructor на сервер Nukkit-MOT, Lumi или другой MOT-совместимый форк.
2. Запустите сервер и примите ресурспак при подключении.
3. В режиме выживания или приключения введите `/upgrader`.

> В творческом режиме Bedrock открывает редактор NPC, поэтому меню апгрейдера недоступно.

## Настройки

Основные параметры в `plugins/Upgrader/config.yml`.

```yaml
# Язык меню. rus - русский, eng - английский.
language: "rus"

# Пауза между открытиями меню в секундах.
command-cooldown: 2

# Минимальная и максимальная ставка.
min-bet: 10
max-bet: 1000000

# Суммы на кнопках быстрой ставки и доступные множители.
bets: [100, 1000, 5000, 10000, 50000]
multipliers: [1.2, 1.5, 2.0, 3.0, 6.0, 18.0]

# Комиссия апгрейдера в процентах.
house-edge: 10

animation:
  # Длительность обычной и быстрой прокрутки в секундах.
  spin-seconds: 5.6
  fast-spin-seconds: 1.2
  # Число полных оборотов стрелки.
  spin-turns: 2
```

Чтобы применить изменения, администратор выполняет `/upgrader reload`.

## Автор

**SocialMoods** · [Telegram @socialmoods](https://t.me/socialmoods) · Discord `socialmoods`
