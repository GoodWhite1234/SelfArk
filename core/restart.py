"""Host SQLite integration test, no Android device required."""
import os, sqlite3, subprocess, sys, tempfile
from pathlib import Path

cmd = ["java", "-cp", sys.argv[1], "selfark.RestartTest"]
key = os.urandom(32)
payload = subprocess.check_output(cmd + ["write"], input=key)
with tempfile.TemporaryDirectory() as folder:
    file = Path(folder) / "vault.db"
    db = sqlite3.connect(file)
    db.execute("CREATE TABLE vault(part INTEGER PRIMARY KEY, payload BLOB NOT NULL)")
    size = 128 * 1024
    assert len(payload) > size
    with db:
        for i in range(0, len(payload), size):
            db.execute("INSERT INTO vault VALUES(?,?)", (i // size, payload[i:i+size]))
    db.execute("DELETE FROM vault")
    db.rollback()
    db.close()
    disk = file.read_bytes()
    for text in ("SYNTHETIC_ONLY_", "北斗", "观星课怎么上", "星图课", "selfark.archive"):
        assert text.encode() not in disk
    db = sqlite3.connect(file)
    result = b"".join(row[0] for row in db.execute("SELECT payload FROM vault ORDER BY part"))
    db.close()
    assert payload == result
    subprocess.run(cmd + ["read"], input=key + result, check=True)
    print("PASS SQLite", sqlite3.sqlite_version, "分块 回滚 文件明文抽检")
