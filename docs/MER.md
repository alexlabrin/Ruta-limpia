# MER normalizado | RutaLimpia

```mermaid
erDiagram
    CONTRATANTE ||--o{ ORDEN_LIMPIEZA : "solicita"
    TIPO_ORDEN  ||--o{ ORDEN_LIMPIEZA : "clasifica"

    CONTRATANTE {
        int id PK
        varchar codigo UK "ENT-0001"
        varchar nombre "NOT NULL"
        varchar correo "NOT NULL"
    }
    TIPO_ORDEN {
        int id PK
        varchar nombre UK "LimpiezaVidrios | LimpiezaTapices"
    }
    ORDEN_LIMPIEZA {
        int id PK
        int tipo_id FK
        varchar codigo UK "LIM-0001"
        varchar descripcion
        int cantidad_visitas "1 a 100"
        varchar estado "Pendiente | En proceso | Finalizada"
        int contratante_id FK
        int metros_cuadrados "solo vidrios, 1 a 500"
        varchar acceso "solo vidrios: Normal | Especial"
        varchar material "solo tapices: Tela | Cuero"
        varchar tratamiento "solo tapices: Normal | Profundo"
    }
```

## Decisiones (para la defensa EA3)
- **Relación 1:N**: un contratante tiene cero o muchas solicitudes; cada solicitud pertenece a exactamente un contratante (`contratante_id` NOT NULL + FK).
- **Subtipos**: una sola tabla `orden_limpieza` con `tipo_id` (tabla `tipo_orden`) y los atributos propios de cada subtipo como columnas anulables. El `CHECK ck_orden_subtipo` obliga a que cada fila use solo los atributos de su tipo (los del otro quedan en NULL), por lo que no se pierde información. Es la misma estrategia de AulaEquip y FestivalEscena.
- **Normalización**: 1FN (valores atómicos, sin grupos repetidos), 2FN (claves primarias simples), 3FN (los datos del contratante y del tipo viven en sus propias tablas; ninguna columna depende de otra no clave).
- **Unicidad e integridad**: `codigo` UNIQUE en ambas tablas, `CHECK` de formato (`LIM-####`, `ENT-####`), visitas 1–100, estados válidos.
- **Valor calculado**: no se guarda; se calcula con `calcularValor()` (evita redundancia).
- **R2** (máximo 5 por contratante) se valida en `RutaLimpiaRepository` con `COUNT(*) ... WHERE contratante_id = ? AND id <> ?`.
