 · **10.** Editar producto con foto · **11.** CRUD de productos# CRM Andino Perú · App Supervisor (Administrador) 📊

App Android para el **supervisor (administrador)** y los **agentes de servicio**: tablero, aprobaciones, **CRUD de productos con foto**, campañas, clientes y modelos de ML.

**Proyecto Final · Caso 07 "CRM Andino Perú"** — Desarrollo de Aplicaciones Móviles · Universidad Continental · 2026-II
**Integrantes:** Jean Piero Huamani Rodriguez · Anghelina Porras Torres  ·  **Docente:** Ing. Guillermo Eduardo Peña García

> CRM Andino Perú es una empresa de software que vende su CRM y módulos (facturación, inventario, planillas, chatbot, página web…) a bodegas, ferreterías y restaurantes, y les da soporte.

## Qué hace (rúbrica · App Administrador)
| Requisito | Dónde en la app | Código |
|---|---|---|
| **Ingreso por rol** (supervisor → panel · agente → cola de tickets) | Login | `ui/screens/LoginScreen.kt`, `ui/navigation/AppNavigation.kt` |
| **Tablero**: KPIs, embudo, pronóstico, ventas mensuales | Panel | `ui/screens/PanelSupervisorScreen.kt`, `ui/components/Graficos.kt` |
| **Pedidos**: cotizaciones por aprobar (descuento > 10 %) y leads del equipo | Panel · Equipo | `viewmodel/GestionViewModel.kt` |
| **CRUD de productos con foto** (crear, editar, dar de baja, reactivar; foto con cámara o galería) | Más → Productos | `ui/screens/ProductosScreen.kt`, `GestionRepository.kt` |
| **Bandeja** del agente: tickets por prioridad (cliente de alto valor primero, SLA 4 h) | Cola (agente) | `ui/screens/AgenteScreens.kt` |
| Clientes en riesgo (ML-02) y más rentables (RFM, CLTV) | Clientes | `PanelSupervisorScreen.kt` |
| Campañas de venta cruzada (Apriori) | Campañas | `DetalleGestionScreens.kt` |
| Modelos de ML y reentrenamiento | Más → Modelos | `DetalleGestionScreens.kt` |
| Modo offline (caché Room + cola de operaciones) y tema claro / oscuro | Sincronización · ☀/🌙 | `data/local/`, `worker/SyncWorker.kt`, `ui/theme/` |

## Arquitectura de la app (MVVM)
```
ui/screens → viewmodel (GestionViewModel, LeadViewModel…) → data/repository → Room (caché JSON + cola) / Retrofit (API)
```

## Arquitectura del sistema
```mermaid
flowchart LR
    subgraph Celular["📱 Apps Android (Kotlin · Compose · Material 3 · MVVM)"]
        P["Portal del Cliente"]
        V["App Vendedor<br/>(empleado)"]
        S["App Supervisor<br/>(administrador / agente)"]
    end
    subgraph Local["En cada app"]
        R[("Room / SQLite<br/>caché + cola offline")]
        W["WorkManager<br/>SyncWorker"]
    end
    API["🌐 API REST Node + Express<br/>JWT · roles · reglas de estado<br/>Render: crm-andino-api.onrender.com"]
    DB[("🐘 PostgreSQL en Neon")]
    ML["🤖 ML (JS): lead scoring, churn,<br/>valor RFM, Apriori · reentrena 1 vez al día"]
    G["Google Identity<br/>(login externo)"]
    P & V & S <--> R
    R <--> W
    W -- "HTTPS + JWT + X-Operacion-UUID" --> API
    P & V & S -- "HTTPS + JWT" --> API
    API <--> DB
    API --> ML --> DB
    P -. "ID token" .-> G -. "verificación" .-> API
```

**Flujo de un pedido (el que se muestra en la demo):**
1. **Portal (cliente)** → pide una cotización eligiendo módulos del catálogo (lead canal PORTAL).
2. **API** → crea el lead y lo asigna al vendedor de la cuenta o del territorio con menos carga.
3. **Vendedor** → sincroniza, contacta, registra la visita con GPS y envía la cotización (si el descuento > 10 % pasa por el supervisor).
4. **Supervisor** → aprueba el descuento; ve el embudo, los clientes en riesgo y el catálogo (CRUD de productos con foto).
5. **Portal** → el cliente acepta la cotización y **paga con QR** (Yape / Plin, simulado) → el lead queda **GANADO** y el pedido **listo**.
6. **Vendedor y supervisor** reciben la notificación "Pago recibido".

## Los 4 repositorios
| Repositorio | Contenido |
|---|---|
| [CRMAndinoPortal](https://github.com/Huamani1569/CRMAndinoPortal) | App del cliente |
| [CRMAndinoVendedorS8](https://github.com/Huamani1569/CRMAndinoVendedorS8) | App del vendedor (empleado) |
| [CRMAndinoSupervisorS8](https://github.com/Huamani1569/CRMAndinoSupervisorS8) | App del supervisor (administrador) y agente |
| [CRMAndinoAPI](https://github.com/Huamani1569/CRMAndinoAPI) | API REST Node + Neon, publicada en Render |

## Cuentas de prueba
| Rol | Correo | Clave | App |
|---|---|---|---|
| Cliente | rosa@ferreteriaeltambo.pe | cliente123 | Portal |
| Vendedor | carlos@crmandino.pe | vendedor123 | Vendedor |
| Supervisor (administrador) | supervisor@crmandino.pe | super123 | Supervisor |
| Agente de servicio | sofia@crmandino.pe | agente123 | Supervisor |

*Son cuentas de prueba de la base de demostración, no claves reales.*

## Seguridad
- Sin `.env` ni claves en el repositorio (`.gitignore`). La API lee `DATABASE_URL`, `JWT_SECRET` y `GOOGLE_CLIENT_IDS` de las variables de entorno de Render.
- La firma del APK (`keystore`) se guarda fuera del repositorio (`../_firma/keystore.properties`).
- Token JWT en `EncryptedSharedPreferences`; nunca se guarda la contraseña.

## Cómo ejecutarlo
1. Abrir en **Android Studio** (JDK 17) → *Gradle Sync* → ejecutar.
2. La app usa `https://crm-andino-api.onrender.com/`.
3. Supervisor: `supervisor@crmandino.pe` / `super123` · Agente: `sofia@crmandino.pe` / `agente123`.

## Capturas
<p>
<img src="docs/capturas/s01_login.jpg" width="200" alt="Login" title="Login">
<img src="docs/capturas/s02_panel.jpg" width="200" alt="Tablero" title="Tablero">
<img src="docs/capturas/s03_panel_graficos.jpg" width="200" alt="Gráficos" title="Gráficos">
<img src="docs/capturas/s05_equipo.jpg" width="200" alt="Equipo" title="Equipo">
<img src="docs/capturas/s07_clientes.jpg" width="200" alt="Clientes (ML)" title="Clientes (ML)">
<img src="docs/capturas/s11_modelos_ml.jpg" width="200" alt="Modelos de ML" title="Modelos de ML">
<img src="docs/capturas/s24_agente_cola.jpg" width="200" alt="Bandeja del agente" title="Bandeja del agente">
<img src="docs/capturas/s25_ticket_detalle.jpg" width="200" alt="Ticket" title="Ticket">
<img src="docs/capturas/s15_panel_oscuro.jpg" width="200" alt="Modo oscuro" title="Modo oscuro">
<img src="docs/capturas/s29_producto_foto.jpg" width="200" alt="Editar producto con foto" title="Editar producto con foto">
<img src="docs/capturas/s30_producto_guardado.jpg" width="200" alt="CRUD de productos" title="CRUD de productos">
</p>

**1.** Login · **2.** Tablero · **3.** Gráficos · **4.** Equipo · **5.** Clientes (ML) · **6.** Modelos de ML · **7.** Bandeja del agente · **8.** Ticket · **9.** Modo oscuro · **10.** Editar producto con foto · **11.** CRUD de productos
