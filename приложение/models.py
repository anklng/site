from pydantic import BaseModel, EmailStr, Field
from typing import Optional

# === ПОЛЬЗОВАТЕЛИ ===
class UserCreate(BaseModel):
    username: str = Field(..., min_length=3, max_length=50)
    email: EmailStr
    password: str = Field(..., min_length=6, max_length=72)

class UserLogin(BaseModel):
    email: EmailStr
    password: str = Field(..., max_length=72)

class UserResponse(BaseModel):
    id: int
    username: str
    email: str
    role: str  # ← ДОБАВЛЯЕМ РОЛЬ
    is_active: bool
    created_at: str

class UserUpdateRole(BaseModel):
    role: str  # admin или user

class UserUpdateStatus(BaseModel):
    is_active: bool

class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"

# === НЕДВИЖИМОСТЬ ===
class PropertyCreate(BaseModel):
    type: str
    rooms: int
    area: float
    price: int
    address: str
    status: Optional[str] = "active"
    land_area: Optional[float] = None

class PropertyResponse(PropertyCreate):
    id: int
    created_at: str

class StatusUpdate(BaseModel):
    status: str