-- =============================================================
-- Travel Booking System - Seed Data
-- Run after create_schema.sql. Every table has at least 15 rows; no NULLs.
-- Rules the data follows (so it matches the application logic):
--   * Booking.total_amount = sum(flight base_price x passengers x class factor)
--                          + sum(room price_per_night x nights)
--     class factor: Economy = 1, Business = 2, First = 3
--   * Confirmed bookings are paid in full (Completed payments).
--   * Pending bookings have a Pending or Failed payment.
--   * Cancelled bookings have a Completed payment and a matching Refund.
--   * No room is booked twice for overlapping dates.
-- =============================================================

USE travel_booking;

-- Customer (15 rows)
INSERT INTO Customer (customer_id, first_name, last_name, email, phone, date_of_birth) VALUES
    (1, 'Emily', 'Nguyen', 'emily.nguyen@example.com', '408-555-0101', '1995-03-14'),
    (2, 'Marcus', 'Johnson', 'marcus.johnson@example.com', '408-555-0102', '1988-07-22'),
    (3, 'Sofia', 'Ramirez', 'sofia.ramirez@example.com', '650-555-0103', '1992-11-05'),
    (4, 'Daniel', 'Kim', 'daniel.kim@example.com', '415-555-0104', '1985-01-30'),
    (5, 'Priya', 'Patel', 'priya.patel@example.com', '510-555-0105', '1998-06-18'),
    (6, 'James', 'O''Connor', 'james.oconnor@example.com', '408-555-0106', '1979-09-09'),
    (7, 'Mei', 'Chen', 'mei.chen@example.com', '669-555-0107', '2000-02-27'),
    (8, 'Lucas', 'Silva', 'lucas.silva@example.com', '650-555-0108', '1993-12-12'),
    (9, 'Hannah', 'Wright', 'hannah.wright@example.com', '415-555-0109', '1990-04-03'),
    (10, 'Omar', 'Haddad', 'omar.haddad@example.com', '510-555-0110', '1987-08-25'),
    (11, 'Grace', 'Tran', 'grace.tran@example.com', '408-555-0111', '1996-10-16'),
    (12, 'Ethan', 'Brooks', 'ethan.brooks@example.com', '669-555-0112', '1982-05-07'),
    (13, 'Aisha', 'Mohammed', 'aisha.mohammed@example.com', '650-555-0113', '1999-01-21'),
    (14, 'Ryan', 'Murphy', 'ryan.murphy@example.com', '415-555-0114', '1991-03-29'),
    (15, 'Linh', 'Pham', 'linh.pham@example.com', '408-555-0115', '1997-07-11');

-- Airline (15 rows)
INSERT INTO Airline (airline_id, airline_code, airline_name, country) VALUES
    (1, 'UA', 'United Airlines', 'United States'),
    (2, 'AA', 'American Airlines', 'United States'),
    (3, 'DL', 'Delta Air Lines', 'United States'),
    (4, 'WN', 'Southwest Airlines', 'United States'),
    (5, 'AS', 'Alaska Airlines', 'United States'),
    (6, 'B6', 'JetBlue Airways', 'United States'),
    (7, 'HA', 'Hawaiian Airlines', 'United States'),
    (8, 'AC', 'Air Canada', 'Canada'),
    (9, 'BA', 'British Airways', 'United Kingdom'),
    (10, 'LH', 'Lufthansa', 'Germany'),
    (11, 'AF', 'Air France', 'France'),
    (12, 'JL', 'Japan Airlines', 'Japan'),
    (13, 'NH', 'All Nippon Airways', 'Japan'),
    (14, 'QF', 'Qantas', 'Australia'),
    (15, 'SQ', 'Singapore Airlines', 'Singapore');

-- Flight (21 rows)
INSERT INTO Flight (flight_id, airline_id, flight_number, departure_city, arrival_city, departure_time, arrival_time, base_price, available_seats) VALUES
    (1, 1, 'UA1520', 'San Jose', 'New York', '2026-12-18 07:00:00', '2026-12-18 15:35:00', 289.00, 112),
    (2, 1, 'UA1521', 'New York', 'San Jose', '2026-12-26 09:15:00', '2026-12-26 12:40:00', 275.00, 98),
    (3, 2, 'AA2210', 'Los Angeles', 'Chicago', '2026-12-19 06:30:00', '2026-12-19 12:25:00', 199.00, 140),
    (4, 3, 'DL0458', 'Seattle', 'Los Angeles', '2026-12-20 10:00:00', '2026-12-20 12:45:00', 149.00, 76),
    (5, 4, 'WN1134', 'San Jose', 'Los Angeles', '2026-12-21 08:10:00', '2026-12-21 09:25:00', 89.00, 130),
    (6, 4, 'WN1135', 'Los Angeles', 'San Jose', '2026-12-23 18:00:00', '2026-12-23 19:15:00', 89.00, 121),
    (7, 5, 'AS0820', 'San Jose', 'Seattle', '2026-12-22 11:30:00', '2026-12-22 13:35:00', 129.00, 64),
    (8, 6, 'B60916', 'New York', 'Chicago', '2026-12-27 13:00:00', '2026-12-27 15:05:00', 159.00, 88),
    (9, 7, 'HA0045', 'San Jose', 'Honolulu', '2026-12-28 09:00:00', '2026-12-28 11:45:00', 399.00, 150),
    (10, 7, 'HA0046', 'Honolulu', 'San Jose', '2027-01-04 14:30:00', '2027-01-04 22:20:00', 389.00, 142),
    (11, 8, 'AC0758', 'Vancouver', 'San Francisco', '2027-01-05 07:45:00', '2027-01-05 10:05:00', 219.00, 70),
    (12, 9, 'BA0286', 'San Francisco', 'London', '2027-01-08 19:40:00', '2027-01-09 14:10:00', 849.00, 180),
    (13, 10, 'LH0455', 'San Francisco', 'Frankfurt', '2027-01-10 15:20:00', '2027-01-11 11:00:00', 799.00, 165),
    (14, 11, 'AF0083', 'San Francisco', 'Paris', '2027-01-12 15:35:00', '2027-01-13 11:20:00', 829.00, 158),
    (15, 12, 'JL0001', 'San Francisco', 'Tokyo', '2027-01-14 13:00:00', '2027-01-15 17:05:00', 1049.00, 190),
    (16, 13, 'NH0007', 'San Francisco', 'Tokyo', '2027-01-15 11:00:00', '2027-01-16 15:15:00', 999.00, 204),
    (17, 14, 'QF0074', 'San Francisco', 'Sydney', '2027-01-16 21:30:00', '2027-01-18 06:45:00', 1199.00, 210),
    (18, 15, 'SQ0031', 'San Francisco', 'Singapore', '2027-01-18 09:40:00', '2027-01-19 18:55:00', 1129.00, 220),
    (19, 2, 'AA2211', 'Chicago', 'Los Angeles', '2026-12-24 16:00:00', '2026-12-24 18:40:00', 209.00, 133),
    (20, 3, 'DL0459', 'Los Angeles', 'Seattle', '2026-12-29 14:20:00', '2026-12-29 17:05:00', 159.00, 81),
    (21, 2, 'AA1450', 'San Jose', 'Los Angeles', '2026-12-21 06:00:00', '2026-12-21 07:20:00', 109.00, 95);

-- Hotel (15 rows)
INSERT INTO Hotel (hotel_id, hotel_name, street_address, city, star_rating, phone) VALUES
    (1, 'Midtown Grand Hotel', '245 W 44th St', 'New York', 4, '212-555-0141'),
    (2, 'Harborview Suites', '1800 Ocean Ave', 'Los Angeles', 4, '310-555-0142'),
    (3, 'Lakeshore Inn', '610 N Lake Shore Dr', 'Chicago', 3, '312-555-0143'),
    (4, 'Emerald Bay Hotel', '1500 2nd Ave', 'Seattle', 4, '206-555-0144'),
    (5, 'Aloha Sands Resort', '2300 Kalakaua Ave', 'Honolulu', 5, '808-555-0145'),
    (6, 'Silicon Valley Lodge', '180 S Market St', 'San Jose', 3, '408-555-0146'),
    (7, 'Golden Gate Plaza', '750 Market St', 'San Francisco', 4, '415-555-0147'),
    (8, 'Thames Riverside Hotel', '12 Belvedere Rd', 'London', 4, '+44-20-5550-0148'),
    (9, 'Hotel Montmartre', '18 Rue Lepic', 'Paris', 3, '+33-1-5550-0149'),
    (10, 'Shinjuku Park Hotel', '3-7-1 Nishi-Shinjuku', 'Tokyo', 5, '+81-3-5550-0150'),
    (11, 'Harbour Lights Hotel', '88 George St', 'Sydney', 4, '+61-2-5550-0151'),
    (12, 'Marina Pearl Hotel', '10 Bayfront Ave', 'Singapore', 5, '+65-5550-0152'),
    (13, 'Mainblick Hotel', '25 Kaiserstrasse', 'Frankfurt', 3, '+49-69-5550-0153'),
    (14, 'Granville Court Hotel', '900 Granville St', 'Vancouver', 3, '604-555-0154'),
    (15, 'Budget Stay Downtown', '455 S Spring St', 'Los Angeles', 2, '213-555-0155');

-- Room (20 rows)
INSERT INTO Room (room_id, hotel_id, room_number, room_type, price_per_night, max_guests) VALUES
    (1, 1, '1204', 'Double', 289.00, 2),
    (2, 1, '1810', 'Suite', 549.00, 4),
    (3, 2, '305', 'Deluxe', 329.00, 3),
    (4, 2, '512', 'Double', 249.00, 2),
    (5, 3, '220', 'Single', 139.00, 1),
    (6, 4, '701', 'Double', 219.00, 2),
    (7, 5, '1502', 'Suite', 689.00, 4),
    (8, 5, '908', 'Deluxe', 459.00, 3),
    (9, 6, '114', 'Single', 119.00, 1),
    (10, 7, '1620', 'Double', 259.00, 2),
    (11, 8, '403', 'Double', 279.00, 2),
    (12, 9, '21', 'Single', 159.00, 1),
    (13, 10, '2405', 'Deluxe', 399.00, 3),
    (14, 11, '1107', 'Double', 299.00, 2),
    (15, 12, '3301', 'Suite', 799.00, 4),
    (16, 13, '512', 'Double', 189.00, 2),
    (17, 14, '608', 'Double', 179.00, 2),
    (18, 15, '210', 'Single', 89.00, 1),
    (19, 3, '415', 'Double', 169.00, 2),
    (20, 10, '1802', 'Double', 299.00, 2);

-- Booking (18 rows)
INSERT INTO Booking (booking_id, customer_id, booking_date, booking_status, total_amount) VALUES
    (1, 1, '2026-11-01', 'Confirmed', 2876.00),
    (2, 2, '2026-11-02', 'Confirmed', 1243.00),
    (3, 3, '2026-11-03', 'Confirmed', 6399.00),
    (4, 4, '2026-11-04', 'Pending', 3093.00),
    (5, 5, '2026-11-05', 'Confirmed', 676.00),
    (6, 6, '2026-11-06', 'Cancelled', 4093.00),
    (7, 7, '2026-11-07', 'Confirmed', 1224.00),
    (8, 8, '2026-11-08', 'Confirmed', 2453.00),
    (9, 9, '2026-11-09', 'Confirmed', 4492.00),
    (10, 10, '2026-11-10', 'Pending', 4491.00),
    (11, 11, '2026-11-10', 'Confirmed', 5454.00),
    (12, 12, '2026-11-11', 'Confirmed', 1763.00),
    (13, 13, '2026-11-12', 'Confirmed', 777.00),
    (14, 14, '2026-11-12', 'Cancelled', 1555.00),
    (15, 15, '2026-11-13', 'Confirmed', 576.00),
    (16, 1, '2026-11-14', 'Confirmed', 476.00),
    (17, 3, '2026-11-14', 'Pending', 318.00),
    (18, 5, '2026-11-15', 'Confirmed', 537.00);

-- Flight_Booking (19 rows)
INSERT INTO Flight_Booking (booking_id, flight_id, num_passengers, seat_class) VALUES
    (1, 1, 1, 'Economy'),
    (1, 2, 1, 'Economy'),
    (2, 3, 2, 'Economy'),
    (3, 9, 2, 'Economy'),
    (3, 10, 2, 'Economy'),
    (4, 12, 1, 'Business'),
    (5, 5, 1, 'Economy'),
    (5, 6, 1, 'Economy'),
    (6, 15, 2, 'Economy'),
    (7, 7, 1, 'Economy'),
    (8, 14, 2, 'Economy'),
    (9, 16, 1, 'First'),
    (10, 17, 2, 'Economy'),
    (11, 18, 1, 'Business'),
    (12, 4, 3, 'Economy'),
    (14, 13, 1, 'Economy'),
    (15, 8, 1, 'Economy'),
    (16, 19, 1, 'Economy'),
    (17, 20, 2, 'Economy');

-- Hotel_Booking (17 rows)
INSERT INTO Hotel_Booking (booking_id, room_id, check_in_date, check_out_date, num_guests) VALUES
    (1, 1, '2026-12-18', '2026-12-26', 1),
    (2, 19, '2026-12-19', '2026-12-24', 2),
    (3, 7, '2026-12-28', '2027-01-04', 4),
    (4, 11, '2027-01-09', '2027-01-14', 1),
    (5, 4, '2026-12-21', '2026-12-23', 1),
    (6, 13, '2027-01-15', '2027-01-20', 2),
    (7, 6, '2026-12-22', '2026-12-27', 1),
    (8, 12, '2027-01-13', '2027-01-18', 1),
    (9, 20, '2027-01-16', '2027-01-21', 1),
    (10, 14, '2027-01-18', '2027-01-25', 2),
    (11, 15, '2027-01-19', '2027-01-23', 2),
    (12, 3, '2026-12-20', '2026-12-24', 3),
    (13, 10, '2026-12-30', '2027-01-02', 2),
    (14, 16, '2027-01-11', '2027-01-15', 1),
    (15, 5, '2026-12-27', '2026-12-30', 1),
    (16, 18, '2026-12-24', '2026-12-27', 1),
    (18, 17, '2027-01-05', '2027-01-08', 2);

-- Payment (22 rows)
INSERT INTO Payment (payment_id, booking_id, amount, payment_date, payment_method, payment_status) VALUES
    (1, 1, 2876.00, '2026-11-01 10:00:00', 'Credit Card', 'Completed'),
    (2, 2, 1243.00, '2026-11-02 10:03:00', 'Debit Card', 'Completed'),
    (3, 3, 3199.50, '2026-11-03 10:06:00', 'PayPal', 'Completed'),
    (4, 3, 3199.50, '2026-11-03 18:00:00', 'PayPal', 'Completed'),
    (5, 4, 3093.00, '2026-11-04 10:09:00', 'Bank Transfer', 'Pending'),
    (6, 5, 676.00, '2026-11-05 10:12:00', 'Credit Card', 'Completed'),
    (7, 6, 4093.00, '2026-11-06 10:15:00', 'Debit Card', 'Completed'),
    (8, 6, 4093.00, '2026-11-16 09:30:00', 'Debit Card', 'Refunded'),
    (9, 7, 1224.00, '2026-11-07 10:18:00', 'PayPal', 'Completed'),
    (10, 8, 2453.00, '2026-11-08 10:21:00', 'Bank Transfer', 'Completed'),
    (11, 9, 4492.00, '2026-11-09 10:24:00', 'Credit Card', 'Completed'),
    (12, 10, 4491.00, '2026-11-10 10:27:00', 'Debit Card', 'Failed'),
    (13, 11, 2727.00, '2026-11-10 10:30:00', 'PayPal', 'Completed'),
    (14, 11, 2727.00, '2026-11-10 18:00:00', 'PayPal', 'Completed'),
    (15, 12, 1763.00, '2026-11-11 10:33:00', 'Bank Transfer', 'Completed'),
    (16, 13, 777.00, '2026-11-12 10:36:00', 'Credit Card', 'Completed'),
    (17, 14, 1555.00, '2026-11-12 10:39:00', 'Debit Card', 'Completed'),
    (18, 14, 1555.00, '2026-11-16 09:30:00', 'Debit Card', 'Refunded'),
    (19, 15, 576.00, '2026-11-13 10:42:00', 'PayPal', 'Completed'),
    (20, 16, 476.00, '2026-11-14 10:45:00', 'Bank Transfer', 'Completed'),
    (21, 17, 318.00, '2026-11-14 10:48:00', 'Credit Card', 'Pending'),
    (22, 18, 537.00, '2026-11-15 10:51:00', 'Debit Card', 'Completed');
