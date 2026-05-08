# Sistema de Votación Biométrica - Proof of Concept

> **Estado del proyecto**: 🟡 En desarrollo | **Licencia**: Apache 2.0

---

## ¿Qué es este proyecto?

Es un **Proof of Concept (PoC)** de un sistema de votación con autenticación biométrica por huella dactilar. El sistema permite:

- **Enrolamiento de Voters**: Registrar nuevos participantes capturando 4 muestras de su huella dactilar para generar un template biométrico único
- **Verificación de identidad**: Identificar y verificar que un votante está habilitado para ejercer su derecho al voto mediante su huella dactilar
- **Administración centralizada**: Panel de control para monitorear el estado de todos los servicios del sistema

---

## 🎯 ¿Qué problemas resuelve?

| Problema | Solución que ofrece |
|----------|---------------------|
| **Suplantación de identidad en votaciones** | La autenticación biométrica garantiza que solo la persona autorizada puede votar |
| **Votación múltiple (fraude)** | Cada ciudadano solo puede verificar su identidad una vez, gracias al sistema de templates biométricos |
| **Procesos manuales lentos** | Automatización completa del registro y verificación con tiempos de respuesta en segundos |
| **Falta de trazabilidad** | Cada operación genera logs detallados y se almacena en base de datos con IDs únicos |
| **Dependencia de un solo stack tecnológico** | Arquitectura políglota que demuestra integración entre Java, Python y C# |

---

## 🏗️ Arquitectura del Sistema

```
┌─────────────────────────────────────────────────────────────────────┐
│                           FRONTEND                                   │
│                      (HTML / CSS / JS)                               │
│                      Puerto: Navegador                               │
└─────────────────────────────────────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      BACKEND PRINCIPAL                               │
│                      Java 21 + Javalin 6.1.6                        │
│                      Puerto: 7000                                   │
└─────────────────────────────────────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      BACKEND SECUNDARIO                              │
│                      Python 3.11 + FastAPI                          │
│                      Puerto: 8000                                   │
└─────────────────────────────────────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      SERVICIO NATIVO                                 │
│                      C# .NET Framework 4.8                          │
│                      Puerto: 8765                                   │
└─────────────────────────────────────────────────────────────────────┘
                                  │
            ┌─────────────────────┴─────────────────────┐
            ▼                                           ▼
┌─────────────────────────┐                 ┌─────────────────────────┐
│   LECTOR BIOMÉTRICO     │                 │    BASE DE DATOS        │
│   U.are.U 4500          │                 │    SQLite              │
│   (SDK DigitalPersona)  │                 │    Puerto: Local       │
└─────────────────────────┘                 └─────────────────────────┘
```

### Flujo de datos típico

1. **Usuario** interactúa con el frontend (enrolamiento o verificación)
2. **Javalin (Java)** recibe la solicitud y la procesa
3. **FastAPI (Python)** actúa como gateway hacia el servicio nativo
4. **NativeService (C#)** interactúa directamente con el SDK del lector biométrico
5. **Template generado** se almacena en SQLite para比对 posterior

---

## 🛠️ Tecnologías Utilizadas

| Componente | Tecnología | Versión |
|------------|-------------|---------|
| Frontend | HTML5, CSS3, JavaScript (Vanilla) | - |
| Backend Principal | Java | 21 |
| Framework Web | Javalin | 6.1.6 |
| Backend Secundario | Python | 3.11 |
| API Framework | FastAPI | - |
| Servicio Nativo | C# .NET Framework | 4.8 |
| SDK Biométrico | DigitalPersona U.are.U | 1.6.1 |
| Base de Datos | SQLite | - |

---

## 📋 Requisitos Previos

- **Sistema operativo**: Windows 10/11 (el SDK biométrico es Windows-only)
- **Lector biométrico**: DigitalPersona U.are.U 4500 o compatible
- **Java**: JDK 21
- **Python**: 3.11+
- **.NET Framework**: 4.8
- **Maven**: Para compilar el proyecto Java

---

## 🚀 Cómo ejecutar el proyecto

### Ejecución automática

```bash
# Ejecutar como ADMINISTRADOR
start.bat
```

Este script inicia automáticamente todos los servicios en orden:
1. DpHost Service (servicio de DigitalPersona)
2. NativeService (puerto 8765)
3. FastAPI (puerto 8000)
4. Javalin (puerto 7000)
5. Frontend en navegador

### Ejecución manual

```bash
# 1. Iniciar servicio DpHost
net start DpHost

# 2. Iniciar NativeService
native-service\NativeService\bin\Debug\net48\NativeService.exe

# 3. Iniciar FastAPI
cd fastapi-service
venv\Scripts\activate
uvicorn main:app --port 8000

# 4. Iniciar Javalin
cd backend-java
mvn -q exec:java -Dexec.mainClass=com.biometricpoc.Main
```

---

## 📁 Estructura del Proyecto

```
biometric-voting-poc/
├── backend-java/           # Backend principal en Java (Javalin)
│   ├── src/main/java/
│   │   └── com/biometricpoc/
│   │       ├── Main.java
│   │       ├── controllers/
│   │       ├── models/
│   │       └── services/
│   └── pom.xml
├── fastapi-service/       # Backend secundario en Python (FastAPI)
│   ├── main.py
│   ├── routers/
│   ├── services/
│   ├── db/
│   └── venv/
├── native-service/        # Servicio nativo en C# (.NET 4.8)
│   └── NativeService/
│       ├── Program.cs
│       └── NativeService.csproj
├── frontend/              # Interfaz de usuario
│   ├── index.html
│   ├── enroll.html
│   └── verify.html
├── start.bat              # Script de inicio automático
├── stop.bat               # Script de parada
└── .gitignore
```

---

## 🔌 API Endpoints

### FastAPI (Puerto 8000)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/status` | Estado del servicio |
| POST | `/enroll/` | Enrolar nuevo votante (4 samples) |
| POST | `/verify/` | Verificar identidad biométrica |

### Javalin (Puerto 7000)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/status` | Estado del servicio |
| POST | `/api/enroll` | Enrolar nuevo votante |
| POST | `/api/verify` | Verificar identidad |

### NativeService (Puerto 8765)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/status` | Estado del lector biométrico |
| GET | `/capture` | Capturar una muestra de huella |
| POST | `/enroll` | Generar template desde samples |
| POST | `/identify` | Identificar contra templates almacenados |

---

## 👨‍💻 Para Desarrolladores

### ¿Por qué una arquitectura políglota?

Este proyecto demuestra cómo integrar múltiples tecnologías para crear un sistema robusto:

1. **C# (.NET)** es ideal para interactuar con hardware y SDKs nativos como DigitalPersona
2. **Python (FastAPI)** permite crear APIs rápidas con validación de tipos automática
3. **Java (Javalin)** ofrece un backend alternativo robusto y escalable
4. **SQLite** proporciona una base de datos embebida sin configuración

### Cómo extender el sistema

- **Agregar nuevo frontend**: Solo necesitas consumir las APIs de FastAPI o Javalin
- **Cambiar el lector biométrico**: Modificar `native-service/NativeService/Program.cs`
- **Escalar a producción**: Reemplazar SQLite por PostgreSQL/MySQL
- **Agregar auditoría**: Implementar logging centralized con ELK Stack

---

## ⚠️ Limitaciones y Advertencias

- Este es un **Proof of Concept**, no está listo para producción
- El SDK biométrico solo funciona en Windows
- No incluye encriptación de datos sensibles (debe implementarse para producción)
- No hay autenticación entre servicios (debe agregarse en producción)

---

## 🤝 Contribuciones

¡Las contribuciones son bienvenidas! Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

---

## 📄 Licencia

Este proyecto está bajo la licencia Apache 2.0 - ver el archivo [LICENSE](LICENSE) para más detalles.

---

## 📞 Contacto

- **Autor**: David Turizo
- **GitHub**: [@ddturizo-eng](https://github.com/ddturizo-eng)

---

*¿Te gusta este proyecto? ⭐ Dale una estrella en GitHub!*