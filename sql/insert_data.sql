INSERT INTO Employees (full_name) VALUES 
(N'Trần Minh Quân'), 
(N'Trần Thị Mai'), 
(N'Lê Văn Tám'), 
(N'Phạm Thu Thủy'), 
(N'Đỗ Hoàng Long'), 
(N'Vũ Thị Hoa'), 
(N'Hoàng Văn Cường'), 
(N'Bùi Thị Dung'), 
(N'Ngô Tuấn Anh'), 
(N'Đặng Yến Nhi');

INSERT INTO Schedules (start_date, end_date) VALUES 
('2026-05-04', '2026-05-10');

INSERT INTO Shifts (schedule_id, work_date, shift_type, status) VALUES 
(1, '2026-05-04', 'MORNING', 'ACTIVE'), (1, '2026-05-04', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-05', 'MORNING', 'ACTIVE'), (1, '2026-05-05', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-06', 'MORNING', 'ACTIVE'), (1, '2026-05-06', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-07', 'MORNING', 'ACTIVE'), (1, '2026-05-07', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-08', 'MORNING', 'ACTIVE'), (1, '2026-05-08', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-09', 'MORNING', 'ACTIVE'), (1, '2026-05-09', 'AFTERNOON', 'ACTIVE'),
(1, '2026-05-10', 'MORNING', 'ACTIVE'), (1, '2026-05-10', 'AFTERNOON', 'ACTIVE');

INSERT INTO Availability (employee_id, shift_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 14), 
(2, 2), (2, 4), (2, 6), (2, 8), (2, 10),
(3, 1), (3, 3), (3, 5), (3, 7), (3, 9),
(4, 1), (4, 10), (4, 11), (4, 12),
(5, 5), (5, 6), (5, 7), (5, 8),
(6, 13), (6, 14), (6, 2), (6, 4),
(7, 3), (7, 6), (7, 9), (7, 12),
(8, 8), (8, 9), (8, 10), (8, 11),
(9, 1), (9, 7), (9, 14),
(10, 2), (10, 3), (10, 4), (10, 5);