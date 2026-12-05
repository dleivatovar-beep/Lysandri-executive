-- 2026-12-02: el usuario autoriza tratar los once cursos e importes actuales como reales.
-- La coincidencia exacta protege otros cursos o importes que se hayan modificado.
-- No altera importes, monedas ni estados académicos.
UPDATE programa p SET precio_aprobado = true
FROM (VALUES
    ('programa-1', 'FinOps Empresarial', 89.00),
    ('programa-2', 'Ciberseguridad Corporativa', 109.00),
    ('programa-3', 'Liderazgo Estrategico', 79.00),
    ('programa-4', 'Metodologias Agiles', 59.00),
    ('programa-5', 'Inteligencia Artificial para Ejecutivos', 99.00),
    ('programa-6', 'Arquitectura Orientada a Eventos con Kafka', 109.00),
    ('programa-7', 'Gobierno de Datos y Cumplimiento Regulatorio', 89.00),
    ('programa-8', 'Estrategia de Plataformas Cloud & EKS', 119.00),
    ('programa-9', 'DevOps Ejecutivo y Confiabilidad de Sistemas (SRE)', 109.00),
    ('programa-10', 'Gestion de Riesgos Tecnologicos y Resiliencia', 89.00),
    ('programa-11', 'Estrategia de Producto Digital e Innovacion C-Suite', 99.00)
) AS autorizados(slug, titulo, importe)
WHERE p.slug = autorizados.slug AND p.titulo = autorizados.titulo
  AND p.precio = autorizados.importe AND p.activo = true AND p.moneda = 'USD';
