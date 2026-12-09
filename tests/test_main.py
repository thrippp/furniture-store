"""Тест демонстрационного сценария (сквозная проверка модулей)."""
import contextlib
import io
import os
import tempfile
import unittest

import helpers  # noqa: F401  (путь к модулям программы)
import main


class DemoTest(unittest.TestCase):
    def test_tc28_demo_scenario(self):
        """TC-28: сценарий выводит итог 121 699,75 и слот 08.11.2026."""
        with tempfile.TemporaryDirectory() as tmp:
            main.OUT_DIR = tmp
            out = io.StringIO()
            with contextlib.redirect_stdout(out):
                main.demo()
            text = out.getvalue()
            self.assertIn("121 699,75", text)
            self.assertIn("Доставка и сборка: 08.11.2026, BR-1", text)
            self.assertTrue(os.path.exists(
                os.path.join(tmp, "order_20261103-001.json")))


if __name__ == "__main__":
    unittest.main()
