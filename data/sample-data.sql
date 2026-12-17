BEGIN;
INSERT INTO users(id, username) VALUES (1,'Demo');
INSERT INTO listed_items(owner_id, item_name, description, cost_per_day, status) VALUES
 (1,'City bike','Helmet included',180,'available'),
 (1,'Tripod','Aluminium, 150 cm',60,'available'),
 (1,'Projector','HDMI cable included',300,'available'),
 (1,'Tent','Two-person tent',160,'available'),
 (1,'Drill','Two batteries',120,'available'),
 (1,'Kayak','Paddle included',350,'available');
COMMIT;
