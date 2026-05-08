import aiosqlite

DB_PATH = "biometric_poc.db"

async def init_db():
    async with aiosqlite.connect(DB_PATH) as db:
        await db.execute("""
            CREATE TABLE IF NOT EXISTS ciudadanos (
                user_id      TEXT PRIMARY KEY,
                name         TEXT NOT NULL,
                document     TEXT UNIQUE NOT NULL,
                template_b64 TEXT NOT NULL,
                enrolled_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                active       INTEGER DEFAULT 1
            )
        """)
        await db.commit()

async def save_template(user_id: str, name: str, document: str, template_b64: str):
    async with aiosqlite.connect(DB_PATH) as db:
        # Si el documento ya existe, actualiza el template
        existing = await db.execute(
            "SELECT user_id FROM ciudadanos WHERE document=?", (document,)
        )
        row = await existing.fetchone()
        if row:
            await db.execute(
                "UPDATE ciudadanos SET name=?, template_b64=?, enrolled_at=CURRENT_TIMESTAMP WHERE document=?",
                (name, template_b64, document)
            )
            await db.commit()
            return row[0]  # retorna el user_id existente
        else:
            await db.execute(
                "INSERT INTO ciudadanos (user_id, name, document, template_b64) VALUES (?,?,?,?)",
                (user_id, name, document, template_b64)
            )
            await db.commit()
            return user_id

async def get_all_templates():
    async with aiosqlite.connect(DB_PATH) as db:
        db.row_factory = aiosqlite.Row
        async with db.execute(
            "SELECT user_id, name, document, template_b64 FROM ciudadanos WHERE active=1"
        ) as cursor:
            rows = await cursor.fetchall()
            return [dict(r) for r in rows]

async def get_user_by_id(user_id: str):
    async with aiosqlite.connect(DB_PATH) as db:
        db.row_factory = aiosqlite.Row
        async with db.execute(
            "SELECT user_id, name, document FROM ciudadanos WHERE user_id=? AND active=1",
            (user_id,)
        ) as cursor:
            row = await cursor.fetchone()
            return dict(row) if row else None