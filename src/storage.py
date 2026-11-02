"""Загрузка и сохранение справочных данных магазина (JSON-файлы)."""
import json
import os

DATA_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)), "..", "data")


def load_json(name, data_dir=DATA_DIR):
    """Читает JSON-файл из каталога данных и возвращает его содержимое."""
    with open(os.path.join(data_dir, name), encoding="utf-8") as f:
        return json.load(f)


def save_json(obj, path):
    """Сохраняет объект в JSON-файл (UTF-8, с отступами)."""
    folder = os.path.dirname(path)
    if folder:
        os.makedirs(folder, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)


def load_all(data_dir=DATA_DIR):
    """Загружает все справочники в один словарь."""
    return {
        "catalog": load_json("catalog.json", data_dir),
        "warehouses": load_json("warehouses.json", data_dir),
        "suppliers": load_json("suppliers.json", data_dir),
        "stock": load_json("stock.json", data_dir),
        "tariffs": load_json("tariffs.json", data_dir),
        "crews": load_json("crews.json", data_dir),
    }


def index_by(rows, key):
    """Строит словарь «значение ключа -> запись» за один проход, O(n)."""
    return {row[key]: row for row in rows}
