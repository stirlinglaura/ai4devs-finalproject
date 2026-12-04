-- Esquema inicial de RaízA3.
--
-- Convenciones de todo el esquema (ver docs/entrega-1/3-modelo-de-datos.md):
--   • Identificadores: uuid generados por la APLICACIÓN, no por la base. Así una entidad ya
--     tiene identidad antes de guardarse y se la puede referenciar sin ir a la base.
--   • Fechas y horas: timestamptz, siempre en UTC.
--   • Enumeraciones: varchar con CHECK, y no los tipos ENUM de PostgreSQL. ¿Por qué? Porque
--     agregar un valor a un ENUM de Postgres es una migración incómoda; cambiar un CHECK es
--     una línea.
--   • Los hijos de informe_a3 se borran en CASCADA: son parte del agregado, no existen solos.
--
-- ⏳ ENTREGA 2: esta migración todavía no se ejecuta (los adaptadores son en memoria). Se
--    activa al sumar Flyway y el datasource al pom y al application.yml.

-- ════════════════════════════════════════════════════════════════════════════════════════════
--  MÓDULO IDENTIDAD
-- ════════════════════════════════════════════════════════════════════════════════════════════

CREATE TABLE usuario (
    id            uuid         PRIMARY KEY,
    email         varchar(254) NOT NULL,
    nombre        varchar(100) NOT NULL,
    password_hash varchar(100) NOT NULL,
    creado_en     timestamptz  NOT NULL DEFAULT now()
);

-- Email único SIN distinguir mayúsculas: "Ana@X.com" y "ana@x.com" son la misma persona.
-- El índice sobre lower(email) es lo que hace cumplir eso de verdad, incluso si algún día
-- alguien inserta por fuera de la aplicación.
CREATE UNIQUE INDEX ux_usuario_email ON usuario (lower(email));

CREATE TABLE equipo (
    id         uuid         PRIMARY KEY,
    nombre     varchar(100) NOT NULL,
    rubro      varchar(20)  NOT NULL,
    creado_por uuid         NOT NULL REFERENCES usuario (id),
    creado_en  timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT ck_equipo_rubro CHECK (rubro IN ('SOFTWARE', 'INDUSTRIA_AGRO', 'GESTION_SERVICIOS'))
);

CREATE TABLE membresia (
    id         uuid        PRIMARY KEY,
    equipo_id  uuid        NOT NULL REFERENCES equipo (id) ON DELETE CASCADE,
    usuario_id uuid        NOT NULL REFERENCES usuario (id),
    rol_equipo varchar(10) NOT NULL,
    unido_en   timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_membresia_rol CHECK (rol_equipo IN ('ADMIN', 'MIEMBRO')),
    -- Una persona no puede estar dos veces en el mismo equipo.
    CONSTRAINT ux_membresia_equipo_usuario UNIQUE (equipo_id, usuario_id)
);

-- La consulta más frecuente del sistema es "los equipos de este usuario".
CREATE INDEX ix_membresia_usuario ON membresia (usuario_id);

CREATE TABLE invitacion (
    id           uuid        PRIMARY KEY,
    equipo_id    uuid        NOT NULL REFERENCES equipo (id) ON DELETE CASCADE,
    codigo       varchar(12) NOT NULL UNIQUE,
    creada_por   uuid        NOT NULL REFERENCES usuario (id),
    expira_en    timestamptz NOT NULL,
    usos_maximos int         NOT NULL,
    usos         int         NOT NULL DEFAULT 0,
    CONSTRAINT ck_invitacion_usos_maximos CHECK (usos_maximos > 0),
    -- La base también cuida el tope, no solo el dominio: si dos personas usan el mismo código
    -- al mismo tiempo, esto es lo que evita que se pase.
    CONSTRAINT ck_invitacion_usos CHECK (usos >= 0 AND usos <= usos_maximos)
);

-- ════════════════════════════════════════════════════════════════════════════════════════════
--  MÓDULO INFORMES (agregado InformeA3)
-- ════════════════════════════════════════════════════════════════════════════════════════════

CREATE TABLE informe_a3 (
    id                      uuid         PRIMARY KEY,
    equipo_id               uuid         NOT NULL REFERENCES equipo (id) ON DELETE CASCADE,
    autor_id                uuid         NOT NULL REFERENCES usuario (id),
    facilitador_id          uuid         REFERENCES usuario (id),
    titulo                  varchar(200) NOT NULL,
    tipo                    varchar(20)  NOT NULL,
    -- Copiado del equipo al crear: si el equipo cambia de rubro, los A3 viejos no se alteran.
    rubro                   varchar(20)  NOT NULL,
    estado                  varchar(20)  NOT NULL DEFAULT 'BORRADOR',

    -- Solo A3 de No conformidad (ADR-011: un solo agregado, columnas nulas para el otro tipo).
    nc_origen               varchar(200),
    nc_norma                varchar(200),
    nc_requisito            varchar(200),
    nc_correccion_inmediata text,
    nc_correccion_fecha     date,

    eficacia_verificada_por uuid         REFERENCES usuario (id),
    eficacia_fecha          date,
    eficacia_evidencia      text,

    -- Secciones de texto.
    antecedentes            text         NOT NULL DEFAULT '',
    situacion_actual        text         NOT NULL DEFAULT '',
    objetivo_descripcion    text         NOT NULL DEFAULT '',
    objetivo_fecha          date,
    decision_cierre         varchar(20),
    conclusion              text         NOT NULL DEFAULT '',
    plantilla_origen        varchar(100),

    -- Bloqueo optimista: quien modifica manda la versión que leyó. Si no coincide, 409.
    version                 bigint       NOT NULL DEFAULT 0,
    creado_en               timestamptz  NOT NULL DEFAULT now(),
    actualizado_en          timestamptz  NOT NULL DEFAULT now(),
    cerrado_en              timestamptz,

    CONSTRAINT ck_informe_tipo   CHECK (tipo IN ('MEJORA', 'NO_CONFORMIDAD')),
    CONSTRAINT ck_informe_rubro  CHECK (rubro IN ('SOFTWARE', 'INDUSTRIA_AGRO', 'GESTION_SERVICIOS')),
    CONSTRAINT ck_informe_estado CHECK (estado IN ('BORRADOR', 'ANALISIS', 'IMPLEMENTACION', 'SEGUIMIENTO', 'CERRADO')),
    CONSTRAINT ck_informe_decision CHECK (decision_cierre IS NULL OR decision_cierre IN ('ESTANDARIZAR', 'ITERAR')),
    -- Regla del método, también en la base: nadie facilita su propio A3.
    CONSTRAINT ck_informe_facilitador_distinto_autor CHECK (facilitador_id IS NULL OR facilitador_id <> autor_id)
);

-- El filtro por equipo va en TODA consulta de informes: este índice es el que la sostiene.
CREATE INDEX ix_informe_equipo_estado ON informe_a3 (equipo_id, estado);
CREATE INDEX ix_informe_equipo_actualizado ON informe_a3 (equipo_id, actualizado_en DESC);

CREATE TABLE metrica (
    id             uuid         PRIMARY KEY,
    informe_id     uuid         NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    nombre         varchar(200) NOT NULL,
    unidad         varchar(20)  NOT NULL,
    sentido        varchar(20)  NOT NULL,
    linea_base     numeric(18, 4) NOT NULL,
    valor_objetivo numeric(18, 4) NOT NULL,
    -- Nulo hasta la etapa de SEGUIMIENTO: recién ahí se sabe qué pasó.
    resultado      numeric(18, 4),
    CONSTRAINT ck_metrica_sentido CHECK (sentido IN ('MENOR_ES_MEJOR', 'MAYOR_ES_MEJOR'))
);

CREATE INDEX ix_metrica_informe ON metrica (informe_id);

CREATE TABLE cadena_porques (
    id               uuid     PRIMARY KEY,
    informe_id       uuid     NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    orden            smallint NOT NULL,
    problema_inicial text     NOT NULL,
    CONSTRAINT ck_cadena_orden CHECK (orden BETWEEN 1 AND 3),
    CONSTRAINT ux_cadena_informe_orden UNIQUE (informe_id, orden)
);

CREATE TABLE porque (
    id        uuid     PRIMARY KEY,
    cadena_id uuid     NOT NULL REFERENCES cadena_porques (id) ON DELETE CASCADE,
    nivel     smallint NOT NULL,
    texto     text     NOT NULL,
    CONSTRAINT ck_porque_nivel CHECK (nivel BETWEEN 1 AND 5),
    -- Dos respuestas al mismo porqué dejarían de ser una cadena.
    CONSTRAINT ux_porque_cadena_nivel UNIQUE (cadena_id, nivel)
);

CREATE TABLE causa_ishikawa (
    id         uuid        PRIMARY KEY,
    informe_id uuid        NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    -- Sin CHECK a propósito (ADR-010): las categorías válidas las define el .yml del rubro y
    -- las valida el dominio. Un CHECK acá obligaría a una migración por cada rubro nuevo.
    categoria  varchar(40) NOT NULL,
    texto      text        NOT NULL
);

CREATE INDEX ix_causa_ishikawa_informe ON causa_ishikawa (informe_id);

CREATE TABLE causa_raiz (
    id                uuid PRIMARY KEY,
    informe_id        uuid NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    porque_id         uuid REFERENCES porque (id) ON DELETE CASCADE,
    causa_ishikawa_id uuid REFERENCES causa_ishikawa (id) ON DELETE CASCADE,
    descripcion       text NOT NULL,
    -- Una causa raíz nace de un porqué O de una causa de Ishikawa, nunca de las dos ni de
    -- ninguna: es lo que mantiene la trazabilidad de dónde salió.
    CONSTRAINT ck_causa_raiz_un_origen CHECK (
        (porque_id IS NOT NULL AND causa_ishikawa_id IS NULL)
        OR (porque_id IS NULL AND causa_ishikawa_id IS NOT NULL))
);

CREATE INDEX ix_causa_raiz_informe ON causa_raiz (informe_id);

CREATE TABLE contramedida (
    id          uuid         PRIMARY KEY,
    informe_id  uuid         NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    titulo      varchar(200) NOT NULL,
    descripcion text         NOT NULL DEFAULT ''
);

CREATE INDEX ix_contramedida_informe ON contramedida (informe_id);

-- Tabla puente: una contramedida puede atacar varias causas y una causa puede ser atacada por
-- varias contramedidas.
--
-- 📘 La regla de "ninguna contramedida huérfana" NO se puede expresar como un CHECK acá: pedir
--    "al menos una fila en esta tabla" no es algo que una restricción de fila pueda ver. Y
--    además la regla solo aplica al AVANZAR a IMPLEMENTACION, no al guardar. Por eso vive en
--    el dominio (InformeA3.validarListoParaImplementacion), que es donde se conoce el estado.
CREATE TABLE contramedida_causa (
    contramedida_id uuid NOT NULL REFERENCES contramedida (id) ON DELETE CASCADE,
    causa_raiz_id   uuid NOT NULL REFERENCES causa_raiz (id) ON DELETE CASCADE,
    PRIMARY KEY (contramedida_id, causa_raiz_id)
);

CREATE TABLE accion_plan (
    id              uuid        PRIMARY KEY,
    contramedida_id uuid        NOT NULL REFERENCES contramedida (id) ON DELETE CASCADE,
    descripcion     text        NOT NULL,
    responsable_id  uuid        REFERENCES usuario (id),
    fecha_limite    date,
    estado          varchar(20) NOT NULL DEFAULT 'PENDIENTE',
    completada_en   timestamptz,
    CONSTRAINT ck_accion_estado CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'COMPLETADA'))
);

CREATE INDEX ix_accion_contramedida ON accion_plan (contramedida_id);
-- Para la pantalla "mis acciones pendientes".
CREATE INDEX ix_accion_responsable ON accion_plan (responsable_id, estado);

CREATE TABLE historial_estado (
    id              uuid        PRIMARY KEY,
    informe_id      uuid        NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    estado_anterior varchar(20) NOT NULL,
    estado_nuevo    varchar(20) NOT NULL,
    usuario_id      uuid        NOT NULL REFERENCES usuario (id),
    ocurrido_en     timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX ix_historial_informe ON historial_estado (informe_id, ocurrido_en);

-- ════════════════════════════════════════════════════════════════════════════════════════════
--  MÓDULO COACH
-- ════════════════════════════════════════════════════════════════════════════════════════════

CREATE TABLE revision_coach (
    id             uuid        PRIMARY KEY,
    informe_id     uuid        NOT NULL REFERENCES informe_a3 (id) ON DELETE CASCADE,
    seccion        varchar(30) NOT NULL,
    -- SHA-256 en hexadecimal: 64 caracteres. Es la clave del caché.
    hash_contenido char(64)    NOT NULL,
    version_prompt varchar(10) NOT NULL,
    modelo         varchar(60) NOT NULL,
    tokens_entrada int         NOT NULL DEFAULT 0,
    tokens_salida  int         NOT NULL DEFAULT 0,
    latencia_ms    int         NOT NULL DEFAULT 0,
    solicitada_por uuid        NOT NULL REFERENCES usuario (id),
    creada_en      timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_revision_seccion CHECK (seccion IN ('SITUACION_ACTUAL', 'OBJETIVO', 'CAUSA_RAIZ'))
);

-- El índice que hace funcionar el caché: buscar por informe + sección + hash del contenido.
CREATE INDEX ix_revision_cache ON revision_coach (informe_id, seccion, hash_contenido);
-- Para contar el uso por período (el cupo diario por equipo).
CREATE INDEX ix_revision_creada ON revision_coach (creada_en);

CREATE TABLE observacion (
    id           uuid        PRIMARY KEY,
    revision_id  uuid        NOT NULL REFERENCES revision_coach (id) ON DELETE CASCADE,
    tipo         varchar(40) NOT NULL,
    severidad    varchar(10) NOT NULL,
    mensaje      text        NOT NULL,
    pregunta     text        NOT NULL,
    estado       varchar(20) NOT NULL DEFAULT 'PENDIENTE',
    resuelta_por uuid        REFERENCES usuario (id),
    resuelta_en  timestamptz,
    CONSTRAINT ck_observacion_severidad CHECK (severidad IN ('ALTA', 'MEDIA', 'BAJA')),
    CONSTRAINT ck_observacion_estado CHECK (estado IN ('PENDIENTE', 'ACEPTADA', 'DESCARTADA')),
    CONSTRAINT ck_observacion_tipo CHECK (tipo IN (
        'CONFUNDE_SINTOMA_CON_CAUSA', 'HIPOTESIS_SIN_VERIFICAR', 'ATRIBUYE_A_PERSONAS',
        'FALTA_DATO', 'OBJETIVO_NO_MEDIBLE', 'SALTO_LOGICO', 'ALCANCE_DEMASIADO_AMPLIO')),
    -- Si está resuelta, tiene que constar quién y cuándo: el registro de la decisión es el
    -- dato que después permite saber si el coach sirve.
    CONSTRAINT ck_observacion_resuelta CHECK (
        (estado = 'PENDIENTE' AND resuelta_por IS NULL AND resuelta_en IS NULL)
        OR (estado <> 'PENDIENTE' AND resuelta_por IS NOT NULL AND resuelta_en IS NOT NULL))
);

CREATE INDEX ix_observacion_revision ON observacion (revision_id);

-- ════════════════════════════════════════════════════════════════════════════════════════════
--  MÓDULO CONOCIMIENTO (P3)
-- ════════════════════════════════════════════════════════════════════════════════════════════

-- ⏳ ENTREGA 3 (P3): requiere la extensión pgvector (ADR-002).
--    CREATE EXTENSION IF NOT EXISTS vector;
--
--    CREATE TABLE embedding_informe (
--        informe_id  uuid        PRIMARY KEY REFERENCES informe_a3 (id) ON DELETE CASCADE,
--        -- 🔒 equipo_id duplicado a propósito: permite filtrar por equipo en la MISMA consulta
--        --    de similitud, sin JOIN. Un filtro que necesita JOIN es un filtro que se olvida.
--        equipo_id   uuid        NOT NULL REFERENCES equipo (id) ON DELETE CASCADE,
--        embedding   vector(1536) NOT NULL,
--        -- Los vectores de modelos distintos no son comparables entre sí.
--        modelo      varchar(60) NOT NULL,
--        generado_en timestamptz NOT NULL DEFAULT now()
--    );
--
--    CREATE INDEX ix_embedding_equipo ON embedding_informe (equipo_id);
--    CREATE INDEX ix_embedding_vector ON embedding_informe
--        USING hnsw (embedding vector_cosine_ops);
