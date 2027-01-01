--
-- Busqueda de alojamientos por proximidad y disponibilidad
--

CREATE OR REPLACE FUNCTION public.fn_buscar_alojamientos_cercanos(
    p_latitud DOUBLE PRECISION,
    p_longitud DOUBLE PRECISION,
    p_radio_metros DOUBLE PRECISION,
    p_checkin DATE,
    p_checkout DATE,
    p_huespedes INTEGER
)
RETURNS TABLE (
    id INTEGER,
    anfitrion_id INTEGER,
    tipo_id SMALLINT,
    ciudad_id INTEGER,
    politica_id SMALLINT,
    titulo VARCHAR,
    capacidad_max INTEGER,
    precio_base_noche NUMERIC,
    estadia_minima INTEGER,
    estado_publicacion VARCHAR,
    distancia_metros DOUBLE PRECISION,
    ubicacion_geojson JSONB
)
LANGUAGE sql STABLE
SET search_path = public, pg_temp
AS $$
    WITH punto_busqueda AS (
        SELECT ST_SetSRID(
            ST_MakePoint(p_longitud, p_latitud),
            4326
        )::geography AS ubicacion
    )

    SELECT
        a.id,
        a.anfitrion_id,
        a.tipo_id,
        a.ciudad_id,
        a.politica_id,
        a.titulo,
        a.capacidad_max,
        a.precio_base_noche,
        a.estadia_minima,
        a.estado_publicacion,
        ST_Distance(a.ubicacion, pb.ubicacion) AS distancia_metros,
        ST_AsGeoJSON(a.ubicacion::geometry)::jsonb AS ubicacion_geojson

    FROM public.alojamiento a
    CROSS JOIN punto_busqueda pb

    WHERE a.estado_publicacion = 'PUBLICADO'
        AND a.ubicacion IS NOT NULL
        AND p_checkout > p_checkin
        AND p_huespedes > 0
        AND a.capacidad_max >= p_huespedes
        AND (p_checkout - p_checkin) >= a.estadia_minima

        -- Verificar disponibilidad de fechas
        AND public.fn_alojamiento_disponible(
            a.id,
            p_checkin,
            p_checkout
        )

        -- Verificar bloqueos del calendario
        AND NOT EXISTS (
            SELECT 1
            FROM public.bloqueo_calendario bc
            WHERE bc.alojamiento_id = a.id
                AND bc.fecha >= p_checkin
                AND bc.fecha < p_checkout
        )

        -- Filtrar alojamientos dentro del radio solicitado
        AND ST_DWithin(
            a.ubicacion,
            pb.ubicacion,
            p_radio_metros
        )

    -- Ordenar desde el mas cercano al mas lejano
    ORDER BY distancia_metros ASC, a.id;
$$;

-- 
-- Precio sugerido por ubicacion
-- 

CREATE OR REPLACE FUNCTION public.fn_precio_sugerido(
    p_latitud DOUBLE PRECISION,
    p_longitud DOUBLE PRECISION,
    p_tipo_id INTEGER,
    p_capacidad INTEGER,
    p_alojamiento_id INTEGER DEFAULT NULL
)
RETURNS TABLE (
    precio_sugerido NUMERIC,
    cantidad_comparables BIGINT
)
LANGUAGE sql STABLE
SET search_path = public, pg_temp
AS $$
    WITH punto_busqueda AS (
        SELECT ST_SetSRID(
            ST_MakePoint(p_longitud, p_latitud),
            4326
        )::geography AS ubicacion
    )

    SELECT
        ROUND(AVG(a.precio_base_noche), 2) AS precio_sugerido,
        COUNT(*) AS cantidad_comparables

    FROM public.alojamiento a
    CROSS JOIN punto_busqueda pb

    WHERE a.estado_publicacion = 'PUBLICADO'
        AND a.ubicacion IS NOT NULL
        AND a.tipo_id = p_tipo_id
        AND a.capacidad_max = p_capacidad

        -- Excluir el propio alojamiento si ya existe
        AND (
            p_alojamiento_id IS NULL
            OR a.id <> p_alojamiento_id
        )

        -- Considerar alojamientos en un radio de 1 km
        AND ST_DWithin(
            a.ubicacion,
            pb.ubicacion,
            1000
        );
$$;