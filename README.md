# Sistema de Votacion Biométrica - Proof of Concept

**Estado del proyecto**: En desarrollo | **Licencia**: Apache 2.0

---

## Descripcion del Proyecto

Este es un **Proof of Concept (PoC)** de un sistema de votacion con autenticacion biometrica por huella dactilar. El sistema permite:

- **Enrolamiento de Votantes**: Registrar nuevos participantes capturando 4 muestras de su huella dactilar para generar un template biometrico unico
- **Verificacion de Identidad**: Identificar y verificar que un votante esta habilitado para ejercer su derecho al voto mediante su huella dactilar
- **Administracion Centralizada**: Panel de control para monitorear el estado de todos los servicios del sistema

---

## Problemas que Resuelve

| Problema | Solucion que ofrece |
|----------|---------------------|
| Suplantacion de identidad en votaciones | La autenticacion biometrica garantiza que solo la persona autorizada puede votar |
| Votacion multiple (fraude) | Cada ciudadano solo puede verificar su identidad una vez, gracias al sistema de templates biometricos |
| Procesos manuales lentos | Automatizacion completa del registro y verificacion con tiempos de respuesta en segundos |
| Falta de trazabilidad | Cada operacion genera logs detallados y se almacena en base de datos con IDs unicos |
| Dependencia de un solo stack tecnologico | Arquitectura poliglota que demuestra integracion entre Java, Python y C# |

---

## Arquitectura del Sistema

```
                            FRONTEND
                       (HTML / CSS / JS)
                       Puerto: Navegador
                               |
                               V
                    BACKEND PRINCIPAL
                    Java 21 + Javalin 6.1.6
                    Puerto: 7000
                               |
                               V
                    BACKEND SECUNDARIO
                    Python 3.11 + FastAPI
                    Puerto: 8000
                               |
                               V
                    SERVICIO NATIVO
                    C# .NET Framework 4.8
                    Puerto: 8765
                               |
             +-----------------+-----------------+
             |                                   |
             V                                   V
   LECTOR BIOMETRICO                       BASE DE DATOS
   U.are.U 4500                             SQLite
   (SDK DigitalPersona)                    Puerto: Local
```

### Flujo de datos tipico

1. Usuario interactua con el frontend (enrolamiento o verificacion)
2. Javalin (Java) recibe la solicitud y la procesa
3. FastAPI (Python) actuara como gateway hacia el servicio nativo
4. NativeService (C#) interactua directamente con el SDK del lector biometrico
5. Template generado se almacena en SQLite para comparacion posterior

---

## Tecnologias Utilizadas

| Componente | Tecnologia | Version |
|------------|------------|---------|
| Frontend | HTML5, CSS3, JavaScript (Vanilla) | - |
| Backend Principal | Java | 21 |
| Framework Web | Javalin | 6.1.6 |
| Backend Secundario | Python | 3.11 |
| API Framework | FastAPI | - |
| Servicio Nativo | C# .NET Framework | 4.8 |
| SDK Biometrico | DigitalPersona U.are.U | 1.6.1 |
| Base de Datos | SQLite | - |

---

## Requisitos Previos

- **Sistema operativo**: Windows 10/11 (el SDK biometrico es Windows-only)
- **Lector biometrico**: DigitalPersona U.are.U 4500 o compatible
- **Java**: JDK 21
- **Python**: 3.11+
- **.NET Framework**: 4.8
- **Maven**: Para compilar el proyecto Java

---

## Como Ejecutar el Proyecto

### Ejecucion automatica

```bash
# Ejecutar como ADMINISTRADOR
start.bat
```

Este script inicia automaticamente todos los servicios en orden:
1. DpHost Service (servicio de DigitalPersona)
2. NativeService (puerto 8765)
3. FastAPI (puerto 8000)
4. Javalin (puerto 7000)
5. Frontend en navegador

### Ejecucion manual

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

## Estructura del Proyecto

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
├── frontend/              # Interfaz de usuario (no incluido en repo)
│   ├── index.html
│   ├── enroll.html
│   └── verify.html
├── start.bat              # Script de inicio automatico
├── stop.bat               # Script de parada
└── .gitignore
```

---

## API Endpoints

### FastAPI (Puerto 8000)

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | `/status` | Estado del servicio |
| POST | `/enroll/` | Enrolar nuevo votante (4 samples) |
| POST | `/verify/` | Verificar identidad biometrica |

### Javalin (Puerto 7000)

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | `/api/status` | Estado del servicio |
| POST | `/api/enroll` | Enrolar nuevo votante |
| POST | `/api/verify` | Verificar identidad |

### NativeService (Puerto 8765)

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | `/status` | Estado del lector biometrico |
| GET | `/capture` | Capturar una muestra de huella |
| POST | `/enroll` | Generar template desde samples |
| POST | `/identify` | Identificar contra templates almacenados |

---

## Para Desarrolladores

### Por que una arquitectura poliglota?

Este proyecto demuestra como integrar multiples tecnologias para crear un sistema robusto:

1. **C# (.NET)** es ideal para interactuar con hardware y SDKs nativos como DigitalPersona
2. **Python (FastAPI)** permite crear APIs rapidas con validacion de tipos automatica
3. **Java (Javalin)** ofrece un backend alternativo robusto y escalable
4. **SQLite** proporciona una base de datos embebida sin configuracion

### Como extender el sistema

- **Agregar nuevo frontend**: Solo necesitas consumir las APIs de FastAPI o Javalin
- **Cambiar el lector biometrico**: Modificar `native-service/NativeService/Program.cs`
- **Escalar a produccion**: Reemplazar SQLite por PostgreSQL/MySQL
- **Agregar auditoria**: Implementar logging centralized con ELK Stack

---

## Limitaciones y Advertencias

- Este es un **Proof of Concept**, no esta listo para produccion
- El SDK biometrico solo funciona en Windows
- No incluye encriptacion de datos sensibles (debe implementarse para produccion)
- No hay autenticacion entre servicios (debe agregarse en produccion)

---

## Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

---

## Licencia

Este proyecto esta bajo la licencia Apache 2.0 - ver el archivo [LICENSE](LICENSE) para mas detalles.

---

## Contacto

- **Autor**: David Turizo
- **GitHub**: [@ddturizo-eng](https://github.com/ddturizo-eng)