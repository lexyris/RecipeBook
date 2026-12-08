# Как выложить RecipeBook на GitHub и открыть в Android Studio

Коротко: код уже лежит в Origin. Чтобы сдать работу на GitHub, создаёте **новый** репозиторий и отправляете туда те же файлы. Cursor Android Studio сам не ставит — его открываете вы на своём компьютере.

## 1. Создать репозиторий на GitHub

1. Войдите на [github.com](https://github.com) под своим аккаунтом.
2. Нажмите **New repository** (зелёная кнопка или «+» справа сверху).
3. **Repository name:** например `RecipeBook`.
4. Оставьте **Private** или **Public** — как скажет преподаватель.
5. **Не** ставьте галочки README / .gitignore / license: проект уже с файлами, второй README только помешает.
6. Нажмите **Create repository**.
7. GitHub покажет адрес вида `https://github.com/ВАШ_ЛОГИН/RecipeBook.git` — скопируйте его.

## 2. Добавить GitHub как remote и отправить код

Откройте папку проекта в терминале (в Android Studio: **View → Tool Windows → Terminal**).

Если проект уже git-репозиторий (есть папка `.git`):

```bash
git remote add github https://github.com/ВАШ_ЛОГИН/RecipeBook.git
git push -u github main
```

Если `main` GitHub не принимает, попробуйте имя ветки, которое видите у себя:

```bash
git branch
git push -u github HEAD:main
```

GitHub спросит вход. Удобнее **Personal Access Token** вместо пароля: GitHub → Settings → Developer settings → Tokens.

Если origin уже занят (Origin Cursor), вторая ссылка `github` ничему не мешает: Origin остаётся, GitHub — отдельно.

### Если git в папке ещё нет

```bash
cd путь/к/RecipeBook
git init
git add .
git commit -m "RecipeBook: курсовое приложение"
git branch -M main
git remote add origin https://github.com/ВАШ_ЛОГИН/RecipeBook.git
git push -u origin main
```

## 3. Открыть проект в Android Studio (и как сюда связан Cursor)

Cursor — это редактор с ИИ. Android Studio — среда, где собирается и запускается приложение. Их не «склеивают в одну программу». Практичный способ работы:

1. Склонируйте или скопируйте папку RecipeBook на компьютер.
2. Запустите **Android Studio** → **Open** → выберите **корневую папку** проекта (там лежат `settings.gradle.kts` и `app/`). Не открывайте только папку `app`.
3. Дождитесь **Gradle Sync** (полоска снизу). Если просит JDK: **Settings → Build → Gradle → Gradle JDK → 17**.
4. Скачайте SDK: **Tools → SDK Manager** → Android 14/15 и Platform-Tools.
5. Создайте эмулятор: **Device Manager → Create Device** (Pixel, API 24 или новее) или подключите телефон с отладкой по USB.
6. Нажмите зелёный **Run**.

Cursor можно открыть **на ту же папку**: тогда правки из чата сразу видны, а запуск по-прежнему через Android Studio. Либо правьте в Studio, а Cursor используйте как подсказку. Это и есть «подключить Cursor к Android Studio»: общая папка проекта, не плагин внутри Studio.

После правок в Cursor:

- Studio сама предложит синхронизировать Gradle, если менялись `build.gradle.kts`;
- снова нажмите **Run**.

## Частые ошибки

| Сообщение | Что сделать |
| --- | --- |
| SDK location not found | Studio создаст `local.properties` сама; файл в git не кладут |
| Failed to install | Эмулятор выключен или на телефоне нет отладки USB |
| Authentication failed при push | Токен GitHub, не пароль от сайта |
| Unrelated histories | Не создавайте README на GitHub при новом репо |
