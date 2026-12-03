-- Needs /sql/colors.sql (colour ids 101-103) and /sql/categories.sql (category ids 101-102) first
insert into catalogue.product (id, name, description, price, availability, attributes, category_id)
values (1, 'Диван дубовий сірий', 'Диван з масиву дуба. Колір: сірий.', 22499.00, 'IN_STOCK',
        '[{"name": "Каркас", "value": "дуб"}, {"name": "Розміри (Ш × Г × В)", "value": "220 × 95 × 85 см"}]', 102),
       (2, 'Шафа соснова біла', 'Шафа з масиву сосни. Колір: білий.', 12799.00, 'ON_ORDER', '[]', null);

-- Product 1: grey first, then white. Product 2: no colour choice.
insert into catalogue.product_color (product_id, color_id, position)
values (1, 102, 0),
       (1, 101, 1);
