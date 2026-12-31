"""Exercise the v1->v2 SQL in the app migrations using throwaway SQLite copies."""
from pathlib import Path
import re
import sqlite3

root = Path(__file__).resolve().parents[1] / "Android"
fixtures = {
    "FocusTimer": ("focus_sessions", "id INTEGER PRIMARY KEY, phase TEXT, plannedSeconds INTEGER, completedSeconds INTEGER, completedAt INTEGER, wasCompleted INTEGER", (1, "FOCUS", 60, 60, 1000, 1)),
    "SyncNotes": ("notes", "id TEXT PRIMARY KEY, title TEXT, body TEXT, createdAt INTEGER, updatedAt INTEGER, isPinned INTEGER, revision INTEGER, isDeleted INTEGER, remoteId TEXT", ("n", "Old", "", 1, 2, 0, 5, 1, None)),
    "LedgerLite": ("expenses", "id TEXT PRIMARY KEY, title TEXT, amountCents INTEGER, category TEXT, note TEXT, spentAt INTEGER, createdAt INTEGER", ("a", "Tea", 115, "FOOD", "", 1, 1)),
}

for app, (table, schema, row) in fixtures.items():
    original = sqlite3.connect(":memory:")
    original.execute(f"CREATE TABLE {table} ({schema})")
    original.execute(f"INSERT INTO {table} VALUES ({','.join('?' for _ in row)})", row)
    original.commit()
    copy = sqlite3.connect(":memory:")
    original.backup(copy)
    source = next((root / app / "app/src/main").rglob("AppDatabase.kt")).read_text()
    sql = re.findall(r'db.execSQL\("([^"]+)"\)', source)
    copy.execute("BEGIN")
    copy.execute(sql[0])
    copy.rollback()
    assert copy.execute(f"SELECT * FROM {table}").fetchone() == row
    copy.execute("BEGIN")
    for statement in sql:
        copy.execute(statement)
    copy.commit()
    result = copy.execute(f"SELECT * FROM {table}").fetchone()
    assert result[:len(row)] == row
    if app == "FocusTimer":
        for _ in range(2):
            copy.execute("INSERT OR IGNORE INTO focus_sessions(sessionId) VALUES ('same')")
        assert copy.execute("SELECT count(*) FROM focus_sessions").fetchone() == (2,)
    elif app == "LedgerLite":
        assert result[-1] == "USD"
    else:
        assert result[-2] == 1 and len(result[-1]) == 32
    print(app, "migration, rollback and row preservation passed")
