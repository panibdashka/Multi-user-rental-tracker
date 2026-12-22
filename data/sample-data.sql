-- Demo accounts (password in brackets): meelis (meelis123), liisa (liisa123), siim (siim123).
-- Only the bcrypt hashes are stored.
BEGIN;
INSERT INTO users(id, username, password) VALUES
 (1,'meelis','$2b$12$jCYmLi5H4eswb7laZ1zrBuRpkGXJipuakalGgquatnX3lNUxABaUO'),
 (2,'liisa','$2b$12$jMMQI41EOlCwlsB1MO1JyOb4nWcNLnyDSq.KuOMHZC2sHAf4Z4.36'),
 (3,'siim','$2b$12$U87lYcDAajh.skUw.3hKU.tLqsRQwDVcKDstVBSj8/3UxtaeZMd9S');
INSERT INTO listed_items(owner_id, item_name, description, cost_per_day, status) VALUES
 (1,'Pressure washer','160 bar, 10 m hose',8,'available'),
 (2,'Tent (4-person)','Pegs and groundsheet included',6,'available'),
 (1,'Circular saw','Spare blade included',5,'available'),
 (2,'Ladder','Aluminium, 3 sections',5,'available'),
 (3,'Drill','Two batteries',4,'available'),
 (3,'Projector','HDMI cable included',7,'available'),
 (1,'Kayak','Paddle included',9,'available');
COMMIT;
