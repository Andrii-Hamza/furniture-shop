-- Explicit ids 101+, far from the identity sequence (see colors.sql)
insert into catalogue.category (id, name, parent_id)
values (101, 'Дивани', null),
       (102, 'Кутові дивани', 101);
