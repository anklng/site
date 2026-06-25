from sqlalchemy import create_engine, Column, Integer, String, Float, DateTime, Boolean
from sqlalchemy.orm import declarative_base, sessionmaker
from datetime import datetime
import os

os.makedirs('data', exist_ok=True)

SQLALCHEMY_DATABASE_URL = "sqlite:///./data/realty.db"
engine = create_engine(
    SQLALCHEMY_DATABASE_URL,
    connect_args={"check_same_thread": False},
    echo=False
)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

class UserDB(Base):
    __tablename__ = "users"
    id = Column(Integer, primary_key=True, index=True)
    username = Column(String, unique=True, nullable=False)
    email = Column(String, unique=True, nullable=False, index=True)
    hashed_password = Column(String, nullable=False)
    role = Column(String, default="user")  # ← ДОБАВЛЯЕМ РОЛЬ
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.now)

class PropertyDB(Base):
    __tablename__ = "properties"
    id = Column(Integer, primary_key=True, index=True)
    type = Column(String, nullable=False)
    rooms = Column(Integer, nullable=False)
    area = Column(Float, nullable=False)
    price = Column(Integer, nullable=False)
    address = Column(String, nullable=False)
    status = Column(String, default="active")
    land_area = Column(Float, nullable=True)
    created_at = Column(DateTime, default=datetime.now)
    user_id = Column(Integer, nullable=True)

Base.metadata.create_all(bind=engine)

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()