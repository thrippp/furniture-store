"""Общие функции тестов: путь к модулям программы и свежая копия данных."""
import copy
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "src"))

import storage  # noqa: E402

_DATA = storage.load_all()


def load_data():
    """Глубокая копия справочников: тесты не влияют друг на друга."""
    return copy.deepcopy(_DATA)
