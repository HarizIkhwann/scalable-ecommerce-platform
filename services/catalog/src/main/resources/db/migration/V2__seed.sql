insert into category (slug, name) values ('kitchen', 'Kitchen'), ('desk', 'Desk'), ('carry', 'Carry');

insert into product (name, description, price_sen, stock, category_id, image_path)
select p.name, p.description, p.price_sen, p.stock, c.id, p.image_path
from (values
  ('Ceramic Mug', 'A 350 ml stoneware mug with a matte glaze.', 3500, 25, 'kitchen', '/images/mug.svg'),
  ('Bamboo Tray', 'A serving tray with raised edges.', 4200, 12, 'kitchen', '/images/tray.svg'),
  ('Dinner Plate', 'A 27 cm stoneware plate.', 2800, 40, 'kitchen', '/images/plate.svg'),
  ('Desk Lamp', 'A warm-light lamp with an adjustable arm.', 8900, 8, 'desk', '/images/lamp.svg'),
  ('Notebook', 'A5, dotted pages, lies flat.', 1800, 60, 'desk', '/images/notebook.svg'),
  ('Canvas Tote', 'A heavy cotton bag with an inner pocket.', 3200, 2, 'carry', '/images/tote.svg')
) as p (name, description, price_sen, stock, slug, image_path)
join category c on c.slug = p.slug;
