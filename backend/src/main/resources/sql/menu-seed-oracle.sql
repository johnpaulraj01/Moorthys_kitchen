-- Premium Moorthys Kitchen sample menu.
-- Safe to run repeatedly; existing rows are updated by name.

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Classic Idli' name, 40 price, 'Breakfast' category, 'Veg' type,
              'Soft steamed idli served fresh with sambar and chutney.' description,
              'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name, price, category, type, description, image, healthy, available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Millet Idli' name, 60 price, 'Breakfast' category, 'Veg' type,
              'Wholesome millet idli with sambar and fresh coconut chutney.' description,
              'https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Classic Masala Dosa' name, 90 price, 'Dosa' category, 'Veg' type,
              'Golden crisp dosa filled with spiced potato masala.' description,
              'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Millet Dosa' name, 110 price, 'Dosa' category, 'Veg' type,
              'Thin millet dosa served with sambar and two chutneys.' description,
              'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Ven Pongal' name, 70 price, 'Breakfast' category, 'Veg' type,
              'Comforting rice and lentil pongal finished with ghee and pepper.' description,
              'https://images.unsplash.com/photo-1606491956689-2ea866880c84?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Vegetable Chapati' name, 65 price, 'Chapati' category, 'Veg' type,
              'Soft multigrain chapati with seasonal vegetable kurma.' description,
              'https://images.unsplash.com/photo-1565557623262-b51c2513a641?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Paneer Butter Masala' name, 190 price, 'Lunch' category, 'Veg' type,
              'Paneer cubes in a rich tomato, butter and cashew gravy.' description,
              'https://images.unsplash.com/photo-1631452180539-96aca7d48617?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Vegetable Fried Rice' name, 150 price, 'Fried Rice' category, 'Veg' type,
              'Wok-tossed rice with crisp vegetables and aromatic spices.' description,
              'https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Chicken Fried Rice' name, 210 price, 'Fried Rice' category, 'Non-Veg' type,
              'Chicken and egg fried rice with vegetables and pepper.' description,
              'https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Chicken 65' name, 220 price, 'Starters' category, 'Non-Veg' type,
              'South Indian-style spicy fried chicken with curry leaves.' description,
              'https://images.unsplash.com/photo-1610057099431-d73a1c9d2f2f?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Butter Chicken' name, 280 price, 'Dinner' category, 'Non-Veg' type,
              'Tender chicken in creamy tomato gravy with aromatic spices.' description,
              'https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Chicken Biriyani' name, 260 price, 'Biriyani' category, 'Non-Veg' type,
              'Fragrant basmati rice layered with spiced chicken and herbs.' description,
              'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?auto=format&fit=crop&w=800&q=85' image,
              0 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Vegetable Biriyani' name, 190 price, 'Biriyani' category, 'Veg' type,
              'Fragrant basmati rice cooked with vegetables and whole spices.' description,
              'https://images.unsplash.com/photo-1599043513900-ed6fe01d3833?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'Curd Rice' name, 90 price, 'Lunch' category, 'Veg' type,
              'Cooling curd rice tempered with mustard seeds and curry leaves.' description,
              'https://images.unsplash.com/photo-1606491956689-2ea866880c84?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

MERGE INTO FOOD_ITEMS f
USING (SELECT 'South Indian Meals' name, 180 price, 'Meals' category, 'Veg' type,
              'Traditional vegetarian meals with rice, sambar, curry and more.' description,
              'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=800&q=85' image,
              1 healthy, 1 available FROM dual) s ON (f.name=s.name)
WHEN MATCHED THEN UPDATE SET f.price=s.price, f.category=s.category, f.type=s.type, f.description=s.description, f.image=s.image, f.healthy=s.healthy, f.available=s.available
WHEN NOT MATCHED THEN INSERT (name,price,category,type,description,image,healthy,available)
VALUES (s.name,s.price,s.category,s.type,s.description,s.image,s.healthy,s.available);

COMMIT;
