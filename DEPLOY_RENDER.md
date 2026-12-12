# Publicar Ordearly en Render

## Backend

1. Publica este directorio en un repositorio privado de GitHub. No incluyas `.env`, claves ni datos locales.
2. En Render, crea un Blueprint desde ese repositorio y revisa el costo antes de confirmar. `render.yaml` crea PostgreSQL administrado y el servicio web Docker.
3. Cuando exista la URL del frontend, asigna `CORS_ALLOWED_ORIGINS` a ese origen HTTPS exacto.
4. Flyway creará el esquema vacío al primer arranque. Registra la empresa y el primer administrador desde el frontend.

## Frontend

1. Conecta el repositorio del frontend a Render como Static Site o sincroniza su `render.yaml`.
2. Define `VITE_API_URL` como la URL HTTPS pública del servicio `ordearly-api`.
3. Verifica `/login`, registro de empresa, alta de local, creación de usuario y una comanda antes de usarlo en operación.

La base de producción es nueva y vacía. El PostgreSQL local no se copia. Usa planes con persistencia para cualquier operación con ventas reales y habilita las copias de seguridad que necesites.