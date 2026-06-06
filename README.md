# 📋 WorkTimeTracker — Табель рабочего времени

<p align="center">
  <img src="https://img.shields.io/badge/Android-26%2B-brightgreen?logo=android" />
  <img src="https://img.shields.io/badge/Kotlin-1.9.20-blue?logo=kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-1.5.4-purple" />
  <img src="https://img.shields.io/badge/Room-2.6.1-orange" />
  <img src="https://img.shields.io/badge/Google%20Sheets%20API-v4-green?logo=googlesheets" />
</p>

Мобильное приложение для Android для ведения табеля рабочего времени с синхронизацией через Google Sheets и экспортом отчётов на трёх языках.

---

## ✨ Возможности

### 📅 Календарь
- Тёмное оформление в стиле системного календаря
- Навигация по месяцам
- Отображение отработанных часов и суммы прямо на ячейках дней
- Точка под числом если есть записи за этот день
- Итого часов и сумма за месяц

### ⏱ Учёт времени
- Ввод времени начала и окончания работы
- Автоматический расчёт отработанных часов
- Указание цены за час → автоматический расчёт суммы
- Несколько записей за один день (несколько сотрудников)
- Автодополнение имён сотрудников

### ☁️ Синхронизация Google Sheets
- Авторизация через Google аккаунт
- Автоматическое создание таблицы на Google Drive
- Синхронизация данных между несколькими устройствами
- Открытие таблицы прямо из приложения

### 📄 Экспорт отчёта
- Экспорт в текстовый файл `.txt`
- Три языка в одном файле: 🇷🇺 Русский / 🇬🇧 English / 🇵🇱 Polski
- Валюта: **zł (польский злотый)**
- Сохранение в папку `Документы/Табель/`
- Отправка через любое приложение (Telegram, Email и др.)

---

## 📱 Скриншоты

<p align="center">
  <img src="screenshots/calendar.png" width="320" alt="Главный экран — календарь" />
</p>

| Календарь | Запись дня | Синхронизация |
|:---------:|:----------:|:-------------:|
| Тёмный календарь с данными | Таблица записей за день | Диалог Google Sheets |

---

## 🛠 Технологии

| Технология | Версия | Назначение |
|-----------|--------|-----------|
| Kotlin | 1.9.20 | Язык программирования |
| Jetpack Compose | 1.5.4 | UI |
| Room | 2.6.1 | Локальная база данных |
| KSP | 1.9.20-1.0.14 | Генерация кода Room |
| Google Sheets API | v4 | Синхронизация данных |
| Google Sign-In | 20.7.0 | Авторизация |
| Coroutines | 1.7.3 | Асинхронность |
| ViewModel + StateFlow | 2.6.2 | Архитектура MVVM |

---

## 🚀 Установка и запуск

### Требования
- Android Studio Hedgehog или новее
- Android SDK 26+
- JDK 17

### Шаги

**1. Клонируй репозиторий:**
```bash
git clone https://github.com/radiomonter/Tabulation.git
cd Tabulation/WorkTimeTracker
```

**2. Настрой Google Sheets API:**
- Создай проект в [Google Cloud Console](https://console.cloud.google.com)
- Включи **Google Sheets API** и **Google Drive API**
- Создай OAuth client ID для Android:
  - Package name: `com.example.worktimetracker`
  - SHA-1: получи командой ниже
- Добавь свой email в тестовые пользователи

```bash
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" \
  -alias androiddebugkey -storepass android -keypass android
```

**3. Открой проект в Android Studio:**
```
File → Open → выбери папку WorkTimeTracker
```

**4. Синхронизируй Gradle и запусти:**
```
Build → Build APK(s)
```

---

## 📁 Структура проекта

```
app/src/main/java/com/example/worktimetracker/
├── data/
│   ├── WorkEntry.kt          # Модель данных (Room Entity)
│   ├── WorkDao.kt            # Data Access Object
│   ├── WorkDatabase.kt       # Room Database
│   └── WorkEntryExt.kt       # Расчёт часов и суммы
├── repository/
│   └── WorkRepository.kt     # Репозиторий данных
├── export/
│   ├── ExportManager.kt      # Экспорт в .txt файл
│   └── ReportLocale.kt       # Локализация отчётов (RU/EN/PL)
├── sync/
│   ├── GoogleSheetsManager.kt # Google Sheets API
│   ├── SyncViewModel.kt       # ViewModel синхронизации
│   └── SyncScreen.kt          # UI синхронизации
├── ui/
│   ├── calendar/
│   │   ├── CalendarScreen.kt  # Главный экран
│   │   └── CalendarViewModel.kt
│   └── theme/
│       └── Theme.kt           # Тёмная тема
└── MainActivity.kt
```

---

## 📊 Пример экспортируемого отчёта

```
================================================================
   🇷🇺  РУССКИЙ
================================================================
Табель рабочего времени
Июнь 2026
================================================================
День   | Имя              | Начало  | Конец   | Часы     | Сумма
----------------------------------------------------------------
01.06  | Максим           | 07:00   | 17:00   | 10ч      | 400,00 zł
...
================================================================
Итого часов:  58ч
Итого сумма:  2320,00 zł

================================================================
   🇬🇧  ENGLISH
================================================================
Work Time Report
...

================================================================
   🇵🇱  POLSKI
================================================================
Ewidencja czasu pracy
...
```

---

## 👤 Автор

**Терехов Максим Александрович**  
📧 radiomonter@gmail.com

---

## 📄 Лицензия

MIT License — используй свободно.
