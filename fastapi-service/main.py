from contextlib import asynccontextmanager
from fastapi import FastAPI
from routers import enroll, verify

@asynccontextmanager
async def lifespan(app: FastAPI):
    from db.database import init_db
    await init_db()
    print("[FastAPI] Base de datos inicializada")
    yield

enroll_step = 0

app = FastAPI(title="Biometric POC", lifespan=lifespan)

app.include_router(enroll.router, prefix="/enroll", tags=["enroll"])
app.include_router(verify.router, prefix="/verify", tags=["verify"])

@app.get("/status")
async def status():
    return {"service": "fastapi", "status": "ok"}


@app.get("/enroll/progress")
async def enroll_progress():
    return {"step": enroll_step, "total": 4}