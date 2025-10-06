-- Limpiar datos existentes (importante para evitar duplicados)
DELETE FROM combo_products;
DELETE FROM product_ingredients;
DELETE FROM purchasables;
DELETE FROM ingredients;

-- Insertar ingredientes
INSERT INTO ingredients (id_ingredient, name, stock, unit, minimum_stock) VALUES
(1, 'Pan de hamburguesa', 100, 'unidades', 20),
(2, 'Carne de res', 50, 'kg', 10),
(3, 'Queso cheddar', 30, 'kg', 5),
(4, 'Lechuga', 20, 'unidades', 5),
(5, 'Tomate', 25, 'kg', 5),
(6, 'Cebolla', 15, 'kg', 3),
(7, 'Pan francés', 80, 'unidades', 15),
(8, 'Jamón', 25, 'kg', 5),
(9, 'Huevos', 200, 'unidades', 30),
(10, 'Papas', 100, 'kg', 20),
(11, 'Aceite', 50, 'litros', 10),
(12, 'Sal', 100, 'kg', 10),
(13, 'Pimienta', 10, 'kg', 2),
(14, 'Café', 20, 'kg', 5),
(15, 'Azúcar', 30, 'kg', 5),
(16, 'Leche', 100, 'litros', 20),
(17, 'Harina', 80, 'kg', 15),
(18, 'Manteca', 25, 'kg', 5);

-- Insertar PRODUCTOS individuales (type = 'product')
INSERT INTO purchasables (id_purchasable, type, name, description, category, price) VALUES
(1, 'product', 'Hamburguesa Clásica', 'Hamburguesa con queso, lechuga y tomate', 'Comidas Principales', 1200.00),
(2, 'product', 'Sándwich de jamón y queso', 'Sándwich caliente de jamón y queso', 'Sándwiches', 800.00),
(3, 'product', 'Ensalada César', 'Ensalada con pollo, lechuga y aderezo césar', 'Ensaladas', 1000.00),
(4, 'product', 'Café Americano', 'Café negro americano', 'Bebidas Calientes', 300.00),
(5, 'product', 'Té con leche', 'Té negro con leche caliente', 'Bebidas Calientes', 250.00),
(6, 'product', 'Medialuna', 'Medialuna de manteca', 'Facturería', 150.00),
(7, 'product', 'Porción de torta', 'Torta chocolate o vainilla', 'Postres', 400.00),
(8, 'product', 'Papas Fritas', 'Porción de papas fritas', 'Acompañamientos', 500.00),
(9, 'product', 'Jugo Natural', 'Jugo de naranja natural', 'Bebidas Frías', 350.00);

-- Insertar relaciones PRODUCTO -> INGREDIENTES
-- Hamburguesa Clásica (ID 1)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(1, 1, 1),   -- 1 pan
(1, 2, 200), -- 200g carne
(1, 3, 50),  -- 50g queso
(1, 4, 1),   -- 1 lechuga
(1, 5, 50);  -- 50g tomate

-- Sándwich jamón y queso (ID 2)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(2, 7, 1),   -- 1 pan francés
(2, 8, 100), -- 100g jamón
(2, 3, 50);  -- 50g queso

-- Café Americano (ID 4)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(4, 14, 10), -- 10g café
(4, 15, 5);  -- 5g azúcar

-- Té con leche (ID 5)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(5, 16, 100), -- 100ml leche
(5, 15, 10);  -- 10g azúcar

-- Medialuna (ID 6)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(6, 17, 50),  -- 50g harina
(6, 18, 20);  -- 20g manteca

-- Papas Fritas (ID 8)
INSERT INTO product_ingredients (id_product, id_ingredient, ingredient_amount) VALUES
(8, 10, 200), -- 200g papas
(8, 11, 50);  -- 50ml aceite

-- Insertar COMBOS (type = 'combo')
INSERT INTO purchasables (id_purchasable, type, name, description, category, price) VALUES
(10, 'combo', 'Combo Desayuno Estudiante', 'Café + 2 medialunas', 'Combos', 500.00),
(11, 'combo', 'Combo Almuerzo Económico', 'Hamburguesa + Papas fritas + Gaseosa', 'Combos', 1800.00),
(12, 'combo', 'Combo Vegetariano', 'Ensalada César + Jugo natural', 'Combos', 1200.00),
(13, 'combo', 'Combo Merienda', 'Té con leche + 2 medialunas', 'Combos', 450.00);

-- Insertar relaciones COMBO -> PRODUCTOS
-- Combo Desayuno Estudiante (ID 10)
INSERT INTO combo_products (id_combo, id_product, product_amount) VALUES
(10, 4, 1),  -- 1 Café Americano
(10, 6, 2);  -- 2 Medialunas

-- Combo Almuerzo Económico (ID 11)
INSERT INTO combo_products (id_combo, id_product, product_amount) VALUES
(11, 1, 1),  -- 1 Hamburguesa
(11, 8, 1);  -- 1 Papas Fritas
-- Nota: Gaseosa no está definida como producto

-- Combo Vegetariano (ID 12)
INSERT INTO combo_products (id_combo, id_product, product_amount) VALUES
(12, 3, 1),  -- 1 Ensalada César
(12, 9, 1);  -- 1 Jugo Natural

-- Combo Merienda (ID 13)
INSERT INTO combo_products (id_combo, id_product, product_amount) VALUES
(13, 5, 1),  -- 1 Té con leche
(13, 6, 2);  -- 2 Medialunas