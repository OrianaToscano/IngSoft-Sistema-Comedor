-- schema.sql
-- Creación completa de la base de datos del comedor universitario
-- Este archivo se ejecuta al iniciar la aplicación y crea todas las tablas necesarias

-- Tabla de ingredientes
CREATE TABLE IF NOT EXISTS ingredients (
    id_ingredient BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    unit VARCHAR(50) NOT NULL,
    minimum_stock INTEGER NOT NULL DEFAULT 0
);

-- Tabla principal de productos y combos (herencia SINGLE_TABLE)
CREATE TABLE IF NOT EXISTS purchasables (
    id_purchasable BIGSERIAL PRIMARY KEY,
    type VARCHAR(31) NOT NULL,  -- discriminador para herencia (product/combo)
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    price FLOAT NOT NULL
);

-- Tabla de relación Producto -> Ingredientes
CREATE TABLE IF NOT EXISTS product_ingredients (
    id_product BIGINT NOT NULL,
    id_ingredient BIGINT NOT NULL,
    ingredient_amount INTEGER NOT NULL,
    PRIMARY KEY (id_product, id_ingredient)
);

-- Tabla de relación Combo -> Productos
CREATE TABLE IF NOT EXISTS combo_products (
    id_combo BIGINT NOT NULL,
    id_product BIGINT NOT NULL,
    product_amount INTEGER NOT NULL,
    PRIMARY KEY (id_combo, id_product)
);

-- =============================================================================
-- CONSTRAINTS DE INTEGRIDAD REFERENCIAL
-- =============================================================================

ALTER TABLE product_ingredients
ADD CONSTRAINT fk_product_ingredients_ingredient
FOREIGN KEY (id_ingredient) REFERENCES ingredients(id_ingredient)
ON DELETE CASCADE;

ALTER TABLE combo_products
ADD CONSTRAINT fk_combo_products_product
FOREIGN KEY (id_product) REFERENCES purchasables(id_purchasable)
ON DELETE CASCADE;

-- =============================================================================
-- ÍNDICES PARA MEJOR RENDIMIENTO
-- =============================================================================

-- Índices para búsquedas frecuentes en purchasables
CREATE INDEX IF NOT EXISTS idx_purchasables_category ON purchasables(category);
CREATE INDEX IF NOT EXISTS idx_purchasables_type ON purchasables(type);
CREATE INDEX IF NOT EXISTS idx_purchasables_price ON purchasables(price);

-- Índices para ingredientes
CREATE INDEX IF NOT EXISTS idx_ingredient_name ON ingredients(name);
CREATE INDEX IF NOT EXISTS idx_ingredient_stock ON ingredients(stock);

-- Índices para tablas de relación
CREATE INDEX IF NOT EXISTS idx_product_ingredients_product ON product_ingredients(id_product);
CREATE INDEX IF NOT EXISTS idx_product_ingredients_ingredient ON product_ingredients(id_ingredient);
CREATE INDEX IF NOT EXISTS idx_combo_products_combo ON combo_products(id_combo);
CREATE INDEX IF NOT EXISTS idx_combo_products_product ON combo_products(id_product);

-- =============================================================================
-- CONSTRAINTS DE NEGOCIO
-- =============================================================================

-- Validaciones de datos de negocio
ALTER TABLE purchasables
ADD CONSTRAINT chk_price_positive
CHECK (price >= 0);

ALTER TABLE ingredients
ADD CONSTRAINT chk_stock_non_negative
CHECK (stock >= 0);

ALTER TABLE ingredients
ADD CONSTRAINT chk_minimum_stock_non_negative
CHECK (minimum_stock >= 0);

ALTER TABLE product_ingredients
ADD CONSTRAINT chk_ingredient_amount_positive
CHECK (ingredient_amount > 0);

ALTER TABLE combo_products
ADD CONSTRAINT chk_product_amount_positive
CHECK (product_amount > 0);

-- Unicidad donde sea necesario
ALTER TABLE ingredients
ADD CONSTRAINT uk_ingredient_name
UNIQUE (name);

-- =============================================================================
-- COMENTARIOS DESCRIPTIVOS (PostgreSQL)
-- =============================================================================

COMMENT ON TABLE purchasables IS 'Tabla principal de productos y combos del comedor universitario - Usa herencia SINGLE_TABLE';
COMMENT ON TABLE ingredients IS 'Inventario de ingredientes disponibles para preparar productos';
COMMENT ON TABLE product_ingredients IS 'Relación muchos-a-muchos entre productos e ingredientes con cantidades requeridas';
COMMENT ON TABLE combo_products IS 'Relación muchos-a-muchos entre combos y productos componentes con cantidades';

COMMENT ON COLUMN purchasables.type IS 'Discriminador de herencia: product (Producto individual) o combo (Combo de productos)';
COMMENT ON COLUMN purchasables.price IS 'Precio de venta en pesos argentinos';
COMMENT ON COLUMN purchasables.category IS 'Categoría del producto/combo (ej: Comidas Principales, Bebidas, Combos)';
COMMENT ON COLUMN ingredients.stock IS 'Cantidad actual disponible en inventario';
COMMENT ON COLUMN ingredients.minimum_stock IS 'Stock mínimo antes de generar alerta de reposición';
COMMENT ON COLUMN ingredients.unit IS 'Unidad de medida (kg, unidades, litros, etc.)';
COMMENT ON COLUMN product_ingredients.ingredient_amount IS 'Cantidad de ingrediente requerida para preparar el producto';
COMMENT ON COLUMN combo_products.product_amount IS 'Cantidad de cada producto incluido en el combo';

-- =============================================================================
-- SECUENCIAS PARA AUTO-INCREMENTO (PostgreSQL)
-- =============================================================================

-- Asegurar que las secuencias estén sincronizadas (útil si se importan datos manualmente)
SELECT setval('ingredients_id_ingredient_seq', COALESCE((SELECT MAX(id_ingredient) FROM ingredients), 1), false);
SELECT setval('purchasables_id_purchasable_seq', COALESCE((SELECT MAX(id_purchasable) FROM purchasables), 1), false);