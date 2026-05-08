from fastapi import APIRouter, HTTPException
from services.native_client import capture_fingerprint, identify_fingerprint
from db.database import get_all_templates

router = APIRouter()

@router.post("/")
async def verify():
    print("[Verify] Capturando huella...")
    capture = await capture_fingerprint()

    if not capture.get("success"):
        raise HTTPException(status_code=503, detail=f"Error capturando huella: {capture.get('error')}")

    print("[Verify] Cargando templates de DB...")
    users = await get_all_templates()

    if not users:
        raise HTTPException(status_code=404, detail="No hay usuarios enrolados")

    print(f"[Verify] Comparando contra {len(users)} usuarios...")
    user_ids   = [u["user_id"] for u in users]
    templates  = [u["template_b64"] for u in users]

    result = await identify_fingerprint(capture["sample"], templates, user_ids)

    if result.get("matched"):
        matched = next(u for u in users if u["user_id"] == result["user_id"])
        print(f"[Verify] Match encontrado: {matched['name']}")
        return {
            "matched": True,
            "user_id": matched["user_id"],
            "name": matched["name"],
            "document": matched["document"]
        }

    print("[Verify] No se encontro match")
    return {"matched": False}