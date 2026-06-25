from fastapi import FastAPI, Depends, HTTPException, status, Form
from fastapi.responses import HTMLResponse, RedirectResponse
from sqlalchemy.orm import Session
from datetime import datetime, timedelta
from typing import Optional

from database import get_db, UserDB, PropertyDB
from models import (
    UserCreate, UserLogin, UserResponse, Token,
    PropertyCreate, StatusUpdate, UserUpdateRole, UserUpdateStatus
)
from auth import (
    get_password_hash, verify_password, create_access_token,
    get_current_user, get_current_admin, ACCESS_TOKEN_EXPIRE_MINUTES
)

app = FastAPI(title="Realty CRM", version="1.0.0")

# ============================================
# HTML СТРАНИЦЫ
# ============================================

LOGIN_HTML = """
<!DOCTYPE html>
<html>
<head>
    <title>Вход</title>
    <style>
        body { font-family: Arial; background: #667eea; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .box { background: white; padding: 40px; border-radius: 20px; width: 350px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); }
        h1 { text-align: center; color: #333; }
        input { width: 100%; padding: 10px; margin: 10px 0; border-radius: 10px; border: 1px solid #ddd; box-sizing: border-box; font-size: 14px; }
        button { width: 100%; padding: 12px; background: #4ade80; border: none; border-radius: 10px; cursor: pointer; font-weight: bold; font-size: 16px; }
        button:hover { background: #22c55e; }
        .error { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 5px; display: none; margin: 10px 0; }
        .link { text-align: center; margin-top: 15px; }
        .link a { color: #667eea; text-decoration: none; }
        .link a:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="box">
        <h1>🏠 Вход</h1>
        <div id="error" class="error"></div>
        <form id="loginForm">
            <input type="email" id="email" placeholder="Email" required>
            <input type="password" id="password" placeholder="Пароль" required>
            <button type="submit">🔑 Войти</button>
        </form>
        <div class="link"><a href="/register">Регистрация</a></div>
    </div>
    <script>
        document.getElementById('loginForm').onsubmit = async (e) => {
            e.preventDefault();
            const formData = new FormData();
            formData.append('username', document.getElementById('email').value);
            formData.append('password', document.getElementById('password').value);
            
            const res = await fetch('/auth/login', {
                method: 'POST',
                body: formData
            });
            
            if (res.ok) {
                const data = await res.json();
                localStorage.setItem('access_token', data.access_token);
                window.location.href = '/dashboard';
            } else {
                const err = await res.json();
                document.getElementById('error').style.display = 'block';
                document.getElementById('error').textContent = err.detail || 'Ошибка входа';
            }
        };
    </script>
</body>
</html>
"""

REGISTER_HTML = """
<!DOCTYPE html>
<html>
<head>
    <title>Регистрация</title>
    <style>
        body { font-family: Arial; background: #667eea; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .box { background: white; padding: 40px; border-radius: 20px; width: 350px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); }
        h1 { text-align: center; color: #333; }
        input { width: 100%; padding: 10px; margin: 10px 0; border-radius: 10px; border: 1px solid #ddd; box-sizing: border-box; font-size: 14px; }
        button { width: 100%; padding: 12px; background: #4ade80; border: none; border-radius: 10px; cursor: pointer; font-weight: bold; font-size: 16px; }
        button:hover { background: #22c55e; }
        .error { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 5px; display: none; margin: 10px 0; }
        .success { background: #d4edda; color: #155724; padding: 10px; border-radius: 5px; display: none; margin: 10px 0; }
        .link { text-align: center; margin-top: 15px; }
        .link a { color: #667eea; text-decoration: none; }
        .link a:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="box">
        <h1>📝 Регистрация</h1>
        <div id="error" class="error"></div>
        <div id="success" class="success"></div>
        <form id="registerForm">
            <input type="text" id="username" placeholder="Имя пользователя" required>
            <input type="email" id="email" placeholder="Email" required>
            <input type="password" id="password" placeholder="Пароль" required>
            <button type="submit">Зарегистрироваться</button>
        </form>
        <div class="link"><a href="/login">Вход</a></div>
    </div>
    <script>
        document.getElementById('registerForm').onsubmit = async (e) => {
            e.preventDefault();
            const user = {
                username: document.getElementById('username').value,
                email: document.getElementById('email').value,
                password: document.getElementById('password').value
            };
            
            const res = await fetch('/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(user)
            });
            
            if (res.ok) {
                document.getElementById('success').style.display = 'block';
                document.getElementById('success').textContent = 'Регистрация успешна! Перенаправление...';
                setTimeout(() => { window.location.href = '/login'; }, 1500);
            } else {
                const err = await res.json();
                document.getElementById('error').style.display = 'block';
                document.getElementById('error').textContent = err.detail || 'Ошибка регистрации';
            }
        };
    </script>
</body>
</html>
"""

DASHBOARD_HTML = """
<!DOCTYPE html>
<html>
<head>
    <title>Панель управления</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Arial, sans-serif; background: #f0f2f5; padding: 20px; }
        .header { background: white; padding: 20px 30px; border-radius: 12px; margin-bottom: 25px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .container { max-width: 1400px; margin: 0 auto; }
        .card { background: white; border-radius: 12px; padding: 25px; margin-bottom: 25px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; margin-bottom: 25px; }
        .stat-card { background: white; border-radius: 12px; padding: 20px; text-align: center; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .stat-number { font-size: 32px; font-weight: bold; color: #667eea; }
        .stat-label { font-size: 14px; color: #666; margin-top: 5px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #f8f9fa; font-weight: 600; color: #333; }
        tr:hover { background: #f8f9fa; }
        .btn { padding: 6px 16px; border: none; border-radius: 6px; cursor: pointer; font-size: 13px; font-weight: 600; transition: 0.3s; }
        .btn-primary { background: #667eea; color: white; }
        .btn-primary:hover { background: #5a67d8; }
        .btn-success { background: #22c55e; color: white; }
        .btn-success:hover { background: #16a34a; }
        .btn-danger { background: #ef4444; color: white; }
        .btn-danger:hover { background: #dc2626; }
        .btn-edit { background: #f59e0b; color: white; }
        .btn-edit:hover { background: #d97706; }
        .btn-admin { background: #8b5cf6; color: white; }
        .btn-admin:hover { background: #7c3aed; }
        .status { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
        .status-active { background: #22c55e; color: white; }
        .status-sold { background: #ef4444; color: white; }
        .status-reserved { background: #f59e0b; color: white; }
        .loading { text-align: center; padding: 30px; color: #666; }
        .filters { display: flex; gap: 15px; flex-wrap: wrap; margin-bottom: 20px; align-items: end; }
        .filters input, .filters select { padding: 8px 12px; border-radius: 6px; border: 1px solid #ddd; font-size: 14px; }
        .filters button { padding: 8px 20px; }
        .modal { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); justify-content: center; align-items: center; z-index: 1000; }
        .modal-content { background: white; border-radius: 16px; padding: 30px; max-width: 500px; width: 90%; max-height: 90vh; overflow-y: auto; }
        .modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        .modal-header h2 { color: #333; }
        .close-btn { background: none; border: none; font-size: 28px; cursor: pointer; color: #999; }
        .close-btn:hover { color: #333; }
        .form-group { margin-bottom: 15px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 5px; color: #333; font-size: 14px; }
        .form-group input, .form-group select { width: 100%; padding: 10px; border-radius: 6px; border: 1px solid #ddd; font-size: 14px; }
        .form-group input:focus, .form-group select:focus { outline: none; border-color: #667eea; }
        .modal-actions { display: flex; gap: 10px; margin-top: 20px; }
        .modal-actions button { flex: 1; padding: 12px; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; }
        .role-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
        .role-admin { background: #8b5cf6; color: white; }
        .role-user { background: #6b7280; color: white; }
        .status-user-active { color: #22c55e; }
        .status-user-inactive { color: #ef4444; }
        .tabs { display: flex; gap: 10px; margin-bottom: 20px; }
        .tab { padding: 10px 25px; border-radius: 8px; border: none; cursor: pointer; font-weight: 600; background: #e5e7eb; }
        .tab.active { background: #667eea; color: white; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>🏠 Панель управления</h1>
            <div>
                <span id="userName" style="margin-right:20px; color:#333;">👤 Загрузка...</span>
                <button onclick="location.href='/admin'" class="btn btn-admin" id="adminBtn" style="display:none;">👑 Админ-панель</button>
                <button onclick="logout()" class="btn btn-danger">Выйти</button>
            </div>
        </div>

        <div class="stats">
            <div class="stat-card"><div class="stat-number" id="totalCount">0</div><div class="stat-label">Всего объектов</div></div>
            <div class="stat-card"><div class="stat-number" id="activeCount">0</div><div class="stat-label">Активных</div></div>
            <div class="stat-card"><div class="stat-number" id="soldCount">0</div><div class="stat-label">Продано</div></div>
            <div class="stat-card"><div class="stat-number" id="reservedCount">0</div><div class="stat-label">В резерве</div></div>
        </div>

        <div class="card">
            <div class="filters">
                <div>
                    <label style="font-weight:600;">Тип:</label>
                    <select id="filterType">
                        <option value="">Все</option>
                        <option value="flat">🏢 Квартира</option>
                        <option value="house">🏠 Дом</option>
                        <option value="commercial">🏬 Коммерция</option>
                    </select>
                </div>
                <div>
                    <label style="font-weight:600;">Статус:</label>
                    <select id="filterStatus">
                        <option value="">Все</option>
                        <option value="active">Активен</option>
                        <option value="sold">Продан</option>
                        <option value="reserved">В резерве</option>
                    </select>
                </div>
                <div>
                    <label style="font-weight:600;">Мин. цена:</label>
                    <input type="number" id="filterMinPrice" placeholder="От" style="width:100px;">
                </div>
                <div>
                    <label style="font-weight:600;">Макс. цена:</label>
                    <input type="number" id="filterMaxPrice" placeholder="До" style="width:100px;">
                </div>
                <button onclick="applyFilters()" class="btn btn-primary">🔍 Применить</button>
                <button onclick="resetFilters()" class="btn" style="background:#ddd;">Сбросить</button>
            </div>
        </div>

        <div style="margin-bottom:20px;">
            <button onclick="openAddModal()" class="btn btn-success" style="padding:12px 30px; font-size:16px;">➕ Добавить объект</button>
        </div>

        <div class="card">
            <div id="propertyList" class="loading">Загрузка...</div>
        </div>
    </div>

    <!-- Модалки (добавление, редактирование) -->
    <div class="modal" id="addModal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>➕ Добавить объект</h2>
                <button class="close-btn" onclick="closeModal('addModal')">×</button>
            </div>
            <form id="addForm">
                <div class="form-group">
                    <label>Тип</label>
                    <select id="addType">
                        <option value="flat">🏢 Квартира</option>
                        <option value="house">🏠 Дом</option>
                        <option value="commercial">🏬 Коммерция</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Комнат</label>
                    <input type="number" id="addRooms" placeholder="Количество комнат" required>
                </div>
                <div class="form-group">
                    <label>Площадь (м²)</label>
                    <input type="number" step="0.1" id="addArea" placeholder="Площадь" required>
                </div>
                <div class="form-group">
                    <label>Цена (₽)</label>
                    <input type="number" id="addPrice" placeholder="Цена" required>
                </div>
                <div class="form-group">
                    <label>Адрес</label>
                    <input type="text" id="addAddress" placeholder="Полный адрес" required>
                </div>
                <div class="modal-actions">
                    <button type="button" onclick="closeModal('addModal')" style="background:#ddd;">Отмена</button>
                    <button type="submit" style="background:#22c55e; color:white;">➕ Добавить</button>
                </div>
            </form>
        </div>
    </div>

    <div class="modal" id="editModal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>✏️ Редактировать объект</h2>
                <button class="close-btn" onclick="closeModal('editModal')">×</button>
            </div>
            <form id="editForm">
                <input type="hidden" id="editId">
                <div class="form-group">
                    <label>Тип</label>
                    <select id="editType">
                        <option value="flat">🏢 Квартира</option>
                        <option value="house">🏠 Дом</option>
                        <option value="commercial">🏬 Коммерция</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Комнат</label>
                    <input type="number" id="editRooms" required>
                </div>
                <div class="form-group">
                    <label>Площадь (м²)</label>
                    <input type="number" step="0.1" id="editArea" required>
                </div>
                <div class="form-group">
                    <label>Цена (₽)</label>
                    <input type="number" id="editPrice" required>
                </div>
                <div class="form-group">
                    <label>Адрес</label>
                    <input type="text" id="editAddress" required>
                </div>
                <div class="form-group">
                    <label>Статус</label>
                    <select id="editStatus">
                        <option value="active">🟢 Активен</option>
                        <option value="sold">🔴 Продан</option>
                        <option value="reserved">🟡 В резерве</option>
                    </select>
                </div>
                <div class="modal-actions">
                    <button type="button" onclick="deleteProperty()" style="background:#ef4444; color:white;">🗑️ Удалить</button>
                    <button type="submit" style="background:#f59e0b; color:white;">💾 Сохранить</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        const token = localStorage.getItem('access_token');
        if (!token) { window.location.href = '/login'; }

        let currentEditId = null;

        // ===== ПРОВЕРКА РОЛИ =====
        async function checkRole() {
            try {
                const res = await fetch('/auth/me', {
                    headers: { 'Authorization': `Bearer ${token}` }
                });
                if (res.ok) {
                    const user = await res.json();
                    if (user.role === 'admin') {
                        document.getElementById('adminBtn').style.display = 'inline-block';
                    }
                }
            } catch(e) {}
        }

        // ===== ЗАГРУЗКА =====
        async function loadData(filters = {}) {
            const listEl = document.getElementById('propertyList');
            listEl.innerHTML = '<div class="loading">⏳ Загрузка...</div>';

            try {
                let url = '/properties?';
                if (filters.type) url += `type=${filters.type}&`;
                if (filters.status) url += `status=${filters.status}&`;
                if (filters.min_price) url += `min_price=${filters.min_price}&`;
                if (filters.max_price) url += `max_price=${filters.max_price}&`;

                const [userRes, propsRes] = await Promise.all([
                    fetch('/auth/me', { headers: { 'Authorization': `Bearer ${token}` } }),
                    fetch(url, { headers: { 'Authorization': `Bearer ${token}` } })
                ]);

                if (userRes.ok) {
                    const user = await userRes.json();
                    document.getElementById('userName').textContent = `👤 ${user.username}`;
                }

                if (propsRes.ok) {
                    const data = await propsRes.json();
                    const props = data.properties || [];

                    document.getElementById('totalCount').textContent = props.length;
                    document.getElementById('activeCount').textContent = props.filter(p => p.status === 'active').length;
                    document.getElementById('soldCount').textContent = props.filter(p => p.status === 'sold').length;
                    document.getElementById('reservedCount').textContent = props.filter(p => p.status === 'reserved').length;

                    if (props.length === 0) {
                        listEl.innerHTML = '<div class="loading">📭 Нет объектов</div>';
                        return;
                    }

                    let html = `
                        <table>
                            <thead>
                                <tr>
                                    <th>Тип</th>
                                    <th>Комнат</th>
                                    <th>Площадь</th>
                                    <th>Цена</th>
                                    <th>Адрес</th>
                                    <th>Статус</th>
                                    <th>Действия</th>
                                </tr>
                            </thead>
                            <tbody>
                    `;

                    props.forEach(p => {
                        html += `
                            <tr>
                                <td>${p.type === 'flat' ? '🏢 Квартира' : p.type === 'house' ? '🏠 Дом' : '🏬 Коммерция'}</td>
                                <td>${p.rooms}</td>
                                <td>${p.area} м²</td>
                                <td>${p.price.toLocaleString()} ₽</td>
                                <td>${p.address}</td>
                                <td><span class="status status-${p.status}">${p.status === 'active' ? 'Активен' : p.status === 'sold' ? 'Продан' : 'В резерве'}</span></td>
                                <td>
                                    <button onclick="openEditModal(${p.id})" class="btn btn-edit">✏️</button>
                                    <button onclick="deletePropertyById(${p.id})" class="btn btn-danger">🗑️</button>
                                </td>
                            </tr>
                        `;
                    });

                    html += '</tbody></table>';
                    listEl.innerHTML = html;
                }
            } catch(e) {
                listEl.innerHTML = '<div class="loading" style="color:red;">❌ Ошибка загрузки</div>';
                console.error(e);
            }
        }

        // ===== ФИЛЬТРЫ =====
        function applyFilters() {
            const filters = {
                type: document.getElementById('filterType').value,
                status: document.getElementById('filterStatus').value,
                min_price: document.getElementById('filterMinPrice').value,
                max_price: document.getElementById('filterMaxPrice').value
            };
            loadData(filters);
        }

        function resetFilters() {
            document.getElementById('filterType').value = '';
            document.getElementById('filterStatus').value = '';
            document.getElementById('filterMinPrice').value = '';
            document.getElementById('filterMaxPrice').value = '';
            loadData({});
        }

        // ===== МОДАЛКИ =====
        function openModal(id) { document.getElementById(id).style.display = 'flex'; }
        function closeModal(id) { document.getElementById(id).style.display = 'none'; }
        function openAddModal() { openModal('addModal'); }

        // ===== ДОБАВЛЕНИЕ =====
        document.getElementById('addForm').onsubmit = async (e) => {
            e.preventDefault();
            const property = {
                type: document.getElementById('addType').value,
                rooms: parseInt(document.getElementById('addRooms').value),
                area: parseFloat(document.getElementById('addArea').value),
                price: parseInt(document.getElementById('addPrice').value),
                address: document.getElementById('addAddress').value.trim()
            };

            try {
                const res = await fetch('/properties', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                    body: JSON.stringify(property)
                });

                if (res.ok) {
                    closeModal('addModal');
                    document.getElementById('addForm').reset();
                    loadData();
                } else {
                    const err = await res.json();
                    alert('❌ ' + err.detail);
                }
            } catch(e) {
                alert('❌ Ошибка добавления');
            }
        };

        // ===== РЕДАКТИРОВАНИЕ =====
        async function openEditModal(id) {
            try {
                const res = await fetch(`/properties/${id}`, {
                    headers: { 'Authorization': `Bearer ${token}` }
                });

                if (res.ok) {
                    const p = await res.json();
                    currentEditId = p.id;
                    document.getElementById('editId').value = p.id;
                    document.getElementById('editType').value = p.type;
                    document.getElementById('editRooms').value = p.rooms;
                    document.getElementById('editArea').value = p.area;
                    document.getElementById('editPrice').value = p.price;
                    document.getElementById('editAddress').value = p.address;
                    document.getElementById('editStatus').value = p.status;
                    openModal('editModal');
                } else {
                    alert('❌ Не удалось загрузить объект');
                }
            } catch(e) {
                alert('❌ Ошибка');
            }
        }

        document.getElementById('editForm').onsubmit = async (e) => {
            e.preventDefault();
            const property = {
                type: document.getElementById('editType').value,
                rooms: parseInt(document.getElementById('editRooms').value),
                area: parseFloat(document.getElementById('editArea').value),
                price: parseInt(document.getElementById('editPrice').value),
                address: document.getElementById('editAddress').value.trim(),
                status: document.getElementById('editStatus').value
            };

            try {
                const res = await fetch(`/properties/${currentEditId}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                    body: JSON.stringify(property)
                });

                if (res.ok) {
                    closeModal('editModal');
                    loadData();
                } else {
                    const err = await res.json();
                    alert('❌ ' + err.detail);
                }
            } catch(e) {
                alert('❌ Ошибка обновления');
            }
        };

        // ===== УДАЛЕНИЕ =====
        async function deletePropertyById(id) {
            if (!confirm('🗑️ Удалить объект #' + id + '?')) return;

            try {
                const res = await fetch(`/properties/${id}`, {
                    method: 'DELETE',
                    headers: { 'Authorization': `Bearer ${token}` }
                });

                if (res.ok) {
                    loadData();
                } else {
                    alert('❌ Ошибка удаления');
                }
            } catch(e) {
                alert('❌ Ошибка');
            }
        }

        async function deleteProperty() {
            await deletePropertyById(currentEditId);
            closeModal('editModal');
        }

        // ===== ВЫХОД =====
        function logout() {
            localStorage.removeItem('access_token');
            window.location.href = '/login';
        }

        // ===== ЗАПУСК =====
        checkRole();
        loadData();
    </script>
</body>
</html>
"""

ADMIN_HTML = """
<!DOCTYPE html>
<html>
<head>
    <title>Админ-панель</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Arial, sans-serif; background: #f0f2f5; padding: 20px; }
        .header { background: white; padding: 20px 30px; border-radius: 12px; margin-bottom: 25px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .container { max-width: 1400px; margin: 0 auto; }
        .card { background: white; border-radius: 12px; padding: 25px; margin-bottom: 25px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #f8f9fa; font-weight: 600; color: #333; }
        .btn { padding: 6px 16px; border: none; border-radius: 6px; cursor: pointer; font-size: 13px; font-weight: 600; transition: 0.3s; }
        .btn-danger { background: #ef4444; color: white; }
        .btn-danger:hover { background: #dc2626; }
        .btn-success { background: #22c55e; color: white; }
        .btn-success:hover { background: #16a34a; }
        .btn-primary { background: #667eea; color: white; }
        .btn-primary:hover { background: #5a67d8; }
        .btn-back { background: #6b7280; color: white; }
        .btn-back:hover { background: #4b5563; }
        .role-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
        .role-admin { background: #8b5cf6; color: white; }
        .role-user { background: #6b7280; color: white; }
        .status-active { color: #22c55e; font-weight: 600; }
        .status-inactive { color: #ef4444; font-weight: 600; }
        .loading { text-align: center; padding: 30px; color: #666; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <div>
                <h1>👑 Админ-панель</h1>
                <span style="font-size:14px; color:#666;">Управление пользователями</span>
            </div>
            <div>
                <span id="adminName" style="margin-right:20px; color:#333;">👤 Загрузка...</span>
                <button onclick="location.href='/dashboard'" class="btn btn-back">← Назад</button>
                <button onclick="logout()" class="btn btn-danger">Выйти</button>
            </div>
        </div>

        <div class="card">
            <h2 style="margin-bottom:20px;">📋 Список пользователей</h2>
            <div id="userList" class="loading">Загрузка...</div>
        </div>
    </div>

    <script>
        const token = localStorage.getItem('access_token');
        if (!token) { window.location.href = '/login'; }

        async function loadUsers() {
            const listEl = document.getElementById('userList');
            listEl.innerHTML = '<div class="loading">⏳ Загрузка...</div>';

            try {
                const [userRes, usersRes] = await Promise.all([
                    fetch('/auth/me', { headers: { 'Authorization': `Bearer ${token}` } }),
                    fetch('/admin/users', { headers: { 'Authorization': `Bearer ${token}` } })
                ]);

                if (!usersRes.ok) {
                    if (usersRes.status === 403) {
                        listEl.innerHTML = '<div class="loading" style="color:red;">⛔ Доступ запрещён. Требуются права администратора.</div>';
                        return;
                    }
                    throw new Error('Ошибка загрузки');
                }

                if (userRes.ok) {
                    const user = await userRes.json();
                    document.getElementById('adminName').textContent = `👤 ${user.username}`;
                }

                const data = await usersRes.json();
                const users = data.users || [];

                if (users.length === 0) {
                    listEl.innerHTML = '<div class="loading">📭 Нет пользователей</div>';
                    return;
                }

                let html = `
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Имя</th>
                                <th>Email</th>
                                <th>Роль</th>
                                <th>Статус</th>
                                <th>Дата регистрации</th>
                                <th>Действия</th>
                            </tr>
                        </thead>
                        <tbody>
                `;

                users.forEach(u => {
                    const isCurrentUser = u.id === data.current_user_id;
                    html += `
                        <tr>
                            <td>${u.id}</td>
                            <td>${u.username}</td>
                            <td>${u.email}</td>
                            <td><span class="role-badge role-${u.role}">${u.role === 'admin' ? '👑 Админ' : '👤 Пользователь'}</span></td>
                            <td class="${u.is_active ? 'status-active' : 'status-inactive'}">${u.is_active ? '✅ Активен' : '❌ Заблокирован'}</td>
                            <td>${u.created_at ? new Date(u.created_at).toLocaleDateString() : ''}</td>
                            <td>
                                ${!isCurrentUser ? `
                                    <button onclick="changeRole(${u.id}, '${u.role === 'admin' ? 'user' : 'admin'}')" class="btn btn-primary">
                                        ${u.role === 'admin' ? '⬇️ Снять админа' : '⬆️ Назначить админом'}
                                    </button>
                                    <button onclick="toggleUserStatus(${u.id}, ${!u.is_active})" class="btn ${u.is_active ? 'btn-danger' : 'btn-success'}">
                                        ${u.is_active ? '🔒 Заблокировать' : '🔓 Разблокировать'}
                                    </button>
                                    <button onclick="deleteUser(${u.id})" class="btn btn-danger">🗑️</button>
                                ` : '<span style="color:#999;">Это вы</span>'}
                            </td>
                        </tr>
                    `;
                });

                html += '</tbody></table>';
                listEl.innerHTML = html;
            } catch(e) {
                listEl.innerHTML = '<div class="loading" style="color:red;">❌ Ошибка загрузки</div>';
                console.error(e);
            }
        }

        // ===== ИЗМЕНЕНИЕ РОЛИ =====
        async function changeRole(userId, newRole) {
            if (!confirm(`Изменить роль пользователя на "${newRole}"?`)) return;

            try {
                const res = await fetch(`/admin/users/${userId}/role`, {
                    method: 'PUT',
                    headers: { 
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}` 
                    },
                    body: JSON.stringify({ role: newRole })
                });

                if (res.ok) {
                    loadUsers();
                } else {
                    const err = await res.json();
                    alert('❌ ' + err.detail);
                }
            } catch(e) {
                alert('❌ Ошибка');
            }
        }

        // ===== БЛОКИРОВКА/РАЗБЛОКИРОВКА =====
        async function toggleUserStatus(userId, newStatus) {
            const action = newStatus ? 'разблокировать' : 'заблокировать';
            if (!confirm(`Вы уверены, что хотите ${action} пользователя?`)) return;

            try {
                const res = await fetch(`/admin/users/${userId}/status`, {
                    method: 'PUT',
                    headers: { 
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}` 
                    },
                    body: JSON.stringify({ is_active: newStatus })
                });

                if (res.ok) {
                    loadUsers();
                } else {
                    const err = await res.json();
                    alert('❌ ' + err.detail);
                }
            } catch(e) {
                alert('❌ Ошибка');
            }
        }

        // ===== УДАЛЕНИЕ =====
        async function deleteUser(userId) {
            if (!confirm('🗑️ Удалить пользователя?')) return;

            try {
                const res = await fetch(`/admin/users/${userId}`, {
                    method: 'DELETE',
                    headers: { 'Authorization': `Bearer ${token}` }
                });

                if (res.ok) {
                    loadUsers();
                } else {
                    const err = await res.json();
                    alert('❌ ' + err.detail);
                }
            } catch(e) {
                alert('❌ Ошибка');
            }
        }

        // ===== ВЫХОД =====
        function logout() {
            localStorage.removeItem('access_token');
            window.location.href = '/login';
        }

        loadUsers();
    </script>
</body>
</html>
"""

# ============================================
# МАРШРУТЫ
# ============================================

@app.get("/", response_class=HTMLResponse)
async def root():
    return RedirectResponse(url="/login")

@app.get("/login", response_class=HTMLResponse)
async def login_page():
    return LOGIN_HTML

@app.get("/register", response_class=HTMLResponse)
async def register_page():
    return REGISTER_HTML

@app.get("/dashboard", response_class=HTMLResponse)
async def dashboard_page():
    return DASHBOARD_HTML

@app.get("/admin", response_class=HTMLResponse)
async def admin_page():
    return ADMIN_HTML

# ============================================
# ЭНДПОИНТЫ АВТОРИЗАЦИИ
# ============================================

@app.post("/auth/register", response_model=UserResponse, status_code=201)
def register(user: UserCreate, db: Session = Depends(get_db)):
    if len(user.password) > 72:
        user.password = user.password[:72]
    
    if db.query(UserDB).filter(UserDB.email == user.email).first():
        raise HTTPException(status_code=400, detail="Email уже зарегистрирован")
    
    if db.query(UserDB).filter(UserDB.username == user.username).first():
        raise HTTPException(status_code=400, detail="Имя пользователя уже занято")
    
    hashed_password = get_password_hash(user.password)
    new_user = UserDB(
        username=user.username,
        email=user.email,
        hashed_password=hashed_password,
        role="user"  # ← по умолчанию user
    )
    db.add(new_user)
    db.commit()
    db.refresh(new_user)
    
    return {
        "id": new_user.id,
        "username": new_user.username,
        "email": new_user.email,
        "role": new_user.role,
        "is_active": new_user.is_active,
        "created_at": new_user.created_at.isoformat() if new_user.created_at else None
    }

@app.post("/auth/login", response_model=Token)
def login(
    username: str = Form(...),
    password: str = Form(...),
    db: Session = Depends(get_db)
):
    db_user = db.query(UserDB).filter(UserDB.email == username).first()
    
    if not db_user or not verify_password(password, db_user.hashed_password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Неверный email или пароль"
        )
    
    if not db_user.is_active:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Ваш аккаунт заблокирован. Обратитесь к администратору."
        )
    
    access_token = create_access_token(
        data={"sub": str(db_user.id), "email": db_user.email}
    )
    
    return {"access_token": access_token, "token_type": "bearer"}

@app.get("/auth/me", response_model=UserResponse)
def get_me(current_user: UserDB = Depends(get_current_user)):
    return {
        "id": current_user.id,
        "username": current_user.username,
        "email": current_user.email,
        "role": current_user.role,
        "is_active": current_user.is_active,
        "created_at": current_user.created_at.isoformat() if current_user.created_at else None
    }

# ============================================
# АДМИН-ЭНДПОИНТЫ
# ============================================

@app.get("/admin/users", response_model=dict)
def get_users(
    db: Session = Depends(get_db),
    current_admin: UserDB = Depends(get_current_admin)
):
    users = db.query(UserDB).all()
    result = []
    for u in users:
        result.append({
            "id": u.id,
            "username": u.username,
            "email": u.email,
            "role": u.role,
            "is_active": u.is_active,
            "created_at": u.created_at.isoformat() if u.created_at else None
        })
    return {
        "users": result,
        "current_user_id": current_admin.id
    }

@app.put("/admin/users/{user_id}/role", response_model=dict)
def update_user_role(
    user_id: int,
    role_update: UserUpdateRole,
    db: Session = Depends(get_db),
    current_admin: UserDB = Depends(get_current_admin)
):
    if user_id == current_admin.id:
        raise HTTPException(status_code=400, detail="Нельзя изменить свою роль")
    
    user = db.query(UserDB).filter(UserDB.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="Пользователь не найден")
    
    if role_update.role not in ["admin", "user"]:
        raise HTTPException(status_code=400, detail="Недопустимая роль")
    
    user.role = role_update.role
    db.commit()
    return {"message": f"Роль пользователя изменена на {role_update.role}"}

@app.put("/admin/users/{user_id}/status", response_model=dict)
def update_user_status(
    user_id: int,
    status_update: UserUpdateStatus,
    db: Session = Depends(get_db),
    current_admin: UserDB = Depends(get_current_admin)
):
    if user_id == current_admin.id:
        raise HTTPException(status_code=400, detail="Нельзя заблокировать себя")
    
    user = db.query(UserDB).filter(UserDB.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="Пользователь не найден")
    
    user.is_active = status_update.is_active
    db.commit()
    return {"message": f"Статус пользователя изменён"}

@app.delete("/admin/users/{user_id}", response_model=dict)
def delete_user(
    user_id: int,
    db: Session = Depends(get_db),
    current_admin: UserDB = Depends(get_current_admin)
):
    if user_id == current_admin.id:
        raise HTTPException(status_code=400, detail="Нельзя удалить себя")
    
    user = db.query(UserDB).filter(UserDB.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="Пользователь не найден")
    
    db.delete(user)
    db.commit()
    return {"message": "Пользователь удалён"}

# ============================================
# ЭНДПОИНТЫ НЕДВИЖИМОСТИ
# ============================================

@app.get("/properties", response_model=dict)
def get_properties(
    type: Optional[str] = None,
    status: Optional[str] = None,
    min_price: Optional[int] = None,
    max_price: Optional[int] = None,
    min_rooms: Optional[int] = None,
    db: Session = Depends(get_db),
    current_user: UserDB = Depends(get_current_user)
):
    query = db.query(PropertyDB)
    if type:
        query = query.filter(PropertyDB.type == type)
    if status:
        query = query.filter(PropertyDB.status == status)
    if min_price:
        query = query.filter(PropertyDB.price >= min_price)
    if max_price:
        query = query.filter(PropertyDB.price <= max_price)
    if min_rooms:
        query = query.filter(PropertyDB.rooms >= min_rooms)
    
    properties = query.all()
    result = []
    for p in properties:
        result.append({
            "id": p.id,
            "type": p.type,
            "rooms": p.rooms,
            "area": p.area,
            "price": p.price,
            "address": p.address,
            "status": p.status,
            "land_area": p.land_area,
            "created_at": p.created_at.isoformat() if p.created_at else None
        })
    return {"total": len(result), "properties": result}

@app.get("/properties/{property_id}", response_model=dict)
def get_property(
    property_id: int,
    db: Session = Depends(get_db),
    current_user: UserDB = Depends(get_current_user)
):
    prop = db.query(PropertyDB).filter(PropertyDB.id == property_id).first()
    if not prop:
        raise HTTPException(status_code=404, detail="Объект не найден")
    return {
        "id": prop.id,
        "type": prop.type,
        "rooms": prop.rooms,
        "area": prop.area,
        "price": prop.price,
        "address": prop.address,
        "status": prop.status,
        "land_area": prop.land_area,
        "created_at": prop.created_at.isoformat() if prop.created_at else None
    }

@app.post("/properties", response_model=dict, status_code=201)
def add_property(
    prop: PropertyCreate,
    db: Session = Depends(get_db),
    current_user: UserDB = Depends(get_current_user)
):
    new_prop = PropertyDB(
        type=prop.type,
        rooms=prop.rooms,
        area=prop.area,
        price=prop.price,
        address=prop.address,
        status=prop.status or "active",
        land_area=prop.land_area,
        user_id=current_user.id
    )
    db.add(new_prop)
    db.commit()
    db.refresh(new_prop)
    return {
        "id": new_prop.id,
        "type": new_prop.type,
        "rooms": new_prop.rooms,
        "area": new_prop.area,
        "price": new_prop.price,
        "address": new_prop.address,
        "status": new_prop.status,
        "land_area": new_prop.land_area,
        "created_at": new_prop.created_at.isoformat() if new_prop.created_at else None
    }

@app.put("/properties/{property_id}", response_model=dict)
def update_property(
    property_id: int,
    prop: PropertyCreate,
    db: Session = Depends(get_db),
    current_user: UserDB = Depends(get_current_user)
):
    existing = db.query(PropertyDB).filter(PropertyDB.id == property_id).first()
    if not existing:
        raise HTTPException(status_code=404, detail="Объект не найден")
    
    existing.type = prop.type
    existing.rooms = prop.rooms
    existing.area = prop.area
    existing.price = prop.price
    existing.address = prop.address
    existing.status = prop.status or "active"
    existing.land_area = prop.land_area
    
    db.commit()
    db.refresh(existing)
    
    return {
        "id": existing.id,
        "type": existing.type,
        "rooms": existing.rooms,
        "area": existing.area,
        "price": existing.price,
        "address": existing.address,
        "status": existing.status,
        "land_area": existing.land_area,
        "created_at": existing.created_at.isoformat() if existing.created_at else None
    }

@app.delete("/properties/{property_id}", response_model=dict)
def delete_property(
    property_id: int,
    db: Session = Depends(get_db),
    current_user: UserDB = Depends(get_current_user)
):
    prop = db.query(PropertyDB).filter(PropertyDB.id == property_id).first()
    if not prop:
        raise HTTPException(status_code=404, detail="Объект не найден")
    db.delete(prop)
    db.commit()
    return {"message": "Объект удалён"}

# ============================================
# ИНИЦИАЛИЗАЦИЯ БД
# ============================================

def init_db():
    db = next(get_db())
    
    # Создаём админа, если нет
    if not db.query(UserDB).filter(UserDB.email == "admin@test.ru").first():
        admin = UserDB(
            username="admin",
            email="admin@test.ru",
            hashed_password=get_password_hash("admin123"),
            role="admin"
        )
        db.add(admin)
        db.commit()
        print("✅ Создан администратор: admin@test.ru / admin123")
    
    # Создаём тестового пользователя
    if not db.query(UserDB).filter(UserDB.email == "user@test.ru").first():
        user = UserDB(
            username="user",
            email="user@test.ru",
            hashed_password=get_password_hash("user123"),
            role="user"
        )
        db.add(user)
        db.commit()
        print("✅ Создан тестовый пользователь: user@test.ru / user123")
    
    # Создаём тестовые объекты
    if db.query(PropertyDB).count() == 0:
        props = [
            PropertyDB(
                type="flat", rooms=3, area=72.5, price=12500000,
                address="Москва, ул. Тверская, д. 15, кв. 42", status="active"
            ),
            PropertyDB(
                type="house", rooms=5, area=180.0, price=45000000,
                address="МО, КП 'Лесной', ул. Сосновая, 7", status="sold", land_area=6.5
            ),
            PropertyDB(
                type="flat", rooms=2, area=45.0, price=8500000,
                address="Москва, ул. Ленина, д. 10, кв. 5", status="reserved"
            )
        ]
        for p in props:
            db.add(p)
        db.commit()
        print("✅ Добавлены тестовые объекты")

# ============================================
# ЗАПУСК
# ============================================

if __name__ == "__main__":
    import uvicorn
    init_db()
    uvicorn.run(app, host="127.0.0.1", port=5000)