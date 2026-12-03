-- Explicit ids far from the identity sequence (1, 2, 3...): an insert through the API in the same test
-- must not collide with these rows by id, otherwise a "duplicate name" test could pass for the wrong reason
insert into catalogue.color (id, name, hex)
values (101, 'Білий', '#FFFFFF'),
       (102, 'Сірий', '#808080'),
       (103, 'Бежевий', '#D9C7AB');
