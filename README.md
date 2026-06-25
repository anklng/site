ОПИСАНИЕ ПРОЕКТА
Realty CRM — это веб-приложение для управления объектами недвижимости с системой авторизации и правами доступа. Проект представляет собой полноценную CRM-систему для риелторских агентств.
ТЕХНОЛОГИИ
Компонент	Технология	Версия
Веб-фреймворк	FastAPI	0.104.1
База данных	SQLite + SQLAlchemy	2.0.23
Авторизация	JWT (python-jose)	3.3.0
Хеширование паролей	bcrypt	4.1.2
Валидация данных	Pydantic	2.5.0
Сервер	Uvicorn	0.24.0
Язык	Python	3.9

ИНСТРУКЦИЯ ПО ЗАПУСКУ
Шаг 1: Установка Python 3.9
Скачай Python 3.9 с официального сайта: https://www.python.org/downloads/release/python-3913/

Запусти установщик

ОБЯЗАТЕЛЬНО поставь галочку "Add Python to PATH"

Нажми "Install Now"
Шаг 3: Создать файлы проекта
Создай в папке realty_crm следующие файлы:

main.py — скопируй код из моего предыдущего сообщения

database.py — код для работы с БД

models.py — Pydantic модели

auth.py — авторизация и роли

requirements.txt — зависимости

Шаг 4: Установить зависимости
Открой терминал (командную строку) в папке проекта:

bash
cd C:\Users\ТвоеИмя\Desktop\realty_crm
Установи все зависимости:

bash
py -3.9 -m pip install -r requirements.txt
Или по одной (если не работает):

bash
py -3.9 -m pip install fastapi==0.104.1 uvicorn==0.24.0 sqlalchemy==2.0.23 pydantic==2.5.0 python-multipart==0.0.6 bcrypt==4.1.2 python-jose==3.3.0 email-validator==2.1.0
Шаг 5: Запустить сервер
bash
py -3.9 main.py
Что ты должен увидеть:

text
✅ Создан администратор: admin@test.ru / admin123
✅ Создан тестовый пользователь: user@test.ru / user123
✅ Добавлены тестовые объекты
INFO:     Uvicorn running on http://127.0.0.1:5000
Шаг 6: Открыть сайт
Открой браузер и перейди по адресу:

text
http://127.0.0.1:5000/login
