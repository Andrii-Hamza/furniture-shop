alter table catalogue.product
    -- Badge on the product card. Default only fills the existing rows, dropped below
    add column availability varchar(20)  not null default 'IN_STOCK'
        check (availability in ('IN_STOCK', 'ON_ORDER', 'OUT_OF_STOCK')),
    -- Specifications as an ordered JSON array: [{"name": "Каркас", "value": "сосна"}, ...].
    -- An array, not an object: jsonb does not keep the order of object keys.
    add column attributes   jsonb        not null default '[]'
        check (jsonb_typeof(attributes) = 'array'),
    -- Filled by the database on insert. updated_at gets mapped in the entity together with the "update product" API
    add column created_at   timestamptz  not null default now(),
    add column updated_at   timestamptz  not null default now();

-- From now on the application always sends availability explicitly
alter table catalogue.product
    alter column availability drop default;
