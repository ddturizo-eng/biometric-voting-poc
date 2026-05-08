from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel
from services.native_client import capture_fingerprint, enroll_fingerprint
from db.database import save_template
import uuid
import main as app_state

router = APIRouter()

class EnrollRequest(BaseModel):
    name: str
    document: str
@router.post("/")
async def enroll(request: Request, data: EnrollRequest):
    app_state.enroll_step = 0
    print(f"[Enroll] Iniciando para {data.name} / {data.document}")
    samples = []

    for i in range(4):
        print(f"[Enroll] Capturando sample {i+1}/4...")
        capture = await capture_fingerprint()
        if not capture.get("success"):
            raise HTTPException(status_code=503, detail=f"Error capturando sample {i+1}: {capture.get('error')}")
        samples.append(capture["sample"])
        app_state.enroll_step = i + 1
        print(f"[Enroll] Sample {i+1} OK")

    print("[Enroll] Generando template...")
    enroll_result = await enroll_fingerprint(samples)

    if not enroll_result.get("success"):
        raise HTTPException(
            status_code=500,
            detail=f"Error generando template: {enroll_result.get('error')}"
        )

    user_id = str(uuid.uuid4())[:8]
    final_id = await save_template(user_id, data.name, data.document, enroll_result["template"])
    print(f"[Enroll] Usuario {final_id} enrolado/actualizado OK")

    return {
        "success": True,
        "user_id": final_id,
        "name": data.name,
        "message": f"{data.name} enrolado correctamente"
    }