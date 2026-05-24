--
INSERT INTO Employees (full_name) VALUES 
(N'Trần Minh Quân'), 
(N'Trần Thị Mai'), 
(N'Lê Văn Tám'), 
(N'Phạm Thu Thủy');

--
INSERT INTO Schedules (start_date, end_date) VALUES 
('2026-05-04', '2026-05-10'),
('2026-05-11', '2026-05-17'),
('2026-05-18', '2026-05-24'),
('2026-05-25', '2026-05-31');

--
INSERT INTO Shifts (schedule_id, work_date, shift_type, status) VALUES 

-- TUẦN 1 (shift_id từ 1 đến 14)
(1, '2026-05-04', 'MORNING', 'ACTIVE'), (1, '2026-05-04', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-05', 'MORNING', 'ACTIVE'), (1, '2026-05-05', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-06', 'MORNING', 'ACTIVE'), (1, '2026-05-06', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-07', 'MORNING', 'ACTIVE'), (1, '2026-05-07', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-08', 'MORNING', 'ACTIVE'), (1, '2026-05-08', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-09', 'MORNING', 'ACTIVE'), (1, '2026-05-09', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-10', 'MORNING', 'ACTIVE'), (1, '2026-05-10', 'AFTERNOON', 'ACTIVE'),

-- TUẦN 2 (shift_id từ 15 đến 28)
(2, '2026-05-11', 'MORNING', 'ACTIVE'), (2, '2026-05-11', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-12', 'MORNING', 'ACTIVE'), (2, '2026-05-12', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-13', 'MORNING', 'ACTIVE'), (2, '2026-05-13', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-14', 'MORNING', 'ACTIVE'), (2, '2026-05-14', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-15', 'MORNING', 'ACTIVE'), (2, '2026-05-15', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-16', 'MORNING', 'ACTIVE'), (2, '2026-05-16', 'AFTERNOON', 'ACTIVE'),
(2, '2026-05-17', 'MORNING', 'ACTIVE'), (2, '2026-05-17', 'AFTERNOON', 'ACTIVE'),

-- TUẦN 3 (shift_id từ 29 đến 42)
(3, '2026-05-18', 'MORNING', 'ACTIVE'), (3, '2026-05-18', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-19', 'MORNING', 'ACTIVE'), (3, '2026-05-19', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-20', 'MORNING', 'ACTIVE'), (3, '2026-05-20', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-21', 'MORNING', 'ACTIVE'), (3, '2026-05-21', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-22', 'MORNING', 'ACTIVE'), (3, '2026-05-22', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-23', 'MORNING', 'ACTIVE'), (3, '2026-05-23', 'AFTERNOON', 'ACTIVE'),
(3, '2026-05-24', 'MORNING', 'ACTIVE'), (3, '2026-05-24', 'AFTERNOON', 'ACTIVE'),

-- TUẦN 4 (shift_id từ 43 đến 56)
(4, '2026-05-25', 'MORNING', 'ACTIVE'), (4, '2026-05-25', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-26', 'MORNING', 'ACTIVE'), (4, '2026-05-26', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-27', 'MORNING', 'ACTIVE'), (4, '2026-05-27', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-28', 'MORNING', 'ACTIVE'), (4, '2026-05-28', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-29', 'MORNING', 'ACTIVE'), (4, '2026-05-29', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-30', 'MORNING', 'ACTIVE'), (4, '2026-05-30', 'AFTERNOON', 'ACTIVE'),
(4, '2026-05-31', 'MORNING', 'ACTIVE'), (4, '2026-05-31', 'AFTERNOON', 'ACTIVE');

--
INSERT INTO Availability (employee_id, shift_id) VALUES 

-- Lịch đăng ký TUẦN 1 (Các ca từ 1 -> 14)
(1, 1), (1, 3), (1, 5), (1, 8), (1, 11), (1, 13),
(2, 2), (2, 4), (2, 6), (2, 9), (2, 12), (2, 14),
(3, 1), (3, 4), (3, 7), (3, 10), (3, 11), (3, 14),
(4, 2), (4, 5), (4, 8), (4, 10), (4, 12), (4, 13),

-- Lịch đăng ký TUẦN 2 (Các ca từ 15 -> 28) 
(1, 16), (1, 17), (1, 19), (1, 23), (1, 26), (1, 27),
(2, 15), (2, 18), (2, 20), (2, 24), (2, 25), (2, 28),
(3, 15), (3, 17), (3, 21), (3, 22), (3, 26), (3, 28),
(4, 16), (4, 18), (4, 21), (4, 22), (4, 24), (4, 25),

-- Lịch đăng ký TUẦN 3 (Các ca từ 29 -> 42) 
(1, 29), (1, 31), (1, 34), (1, 38), (1, 41), (1, 42),
(2, 30), (2, 32), (2, 35), (2, 37), (2, 40), (2, 42),
(3, 29), (3, 33), (3, 36), (3, 39), (3, 41),
(4, 30), (4, 31), (4, 33), (4, 35), (4, 38), (4, 40),

-- Lịch đăng ký TUẦN 4 (Các ca từ 43 -> 56) 
(1, 43), (1, 46), (1, 49), (1, 51), (1, 54), (1, 55),
(2, 44), (2, 45), (2, 48), (2, 52), (2, 53), (2, 56),
(3, 44), (3, 47), (3, 50), (3, 51), (3, 53), (3, 55),
(4, 43), (4, 45), (4, 47), (4, 49), (4, 50), (4, 56);