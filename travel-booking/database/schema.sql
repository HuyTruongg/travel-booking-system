-- =============================================================
-- Travel Booking System - Database Schema
-- CS 157A Term Project
-- Target DBMS: MySQL 8.0.16+ (CHECK constraints are enforced)
-- All columns are NOT NULL, as the project requires.
-- =============================================================

DROP DATABASE IF EXISTS travel_booking;
CREATE DATABASE travel_booking;
USE travel_booking;

-- -------------------------------------------------------------
-- 1. Customer
-- -------------------------------------------------------------
CREATE TABLE Customer (
    customer_id     INT           NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50)   NOT NULL,
    email           VARCHAR(100)  NOT NULL,
    phone           VARCHAR(20)   NOT NULL,
    date_of_birth   DATE          NOT NULL,
    CONSTRAINT pk_customer       PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_email UNIQUE (email)
);

-- -------------------------------------------------------------
-- 2. Airline
-- -------------------------------------------------------------
CREATE TABLE Airline (
    airline_id      INT           NOT NULL AUTO_INCREMENT,
    airline_code    CHAR(2)       NOT NULL,
    airline_name    VARCHAR(100)  NOT NULL,
    country         VARCHAR(50)   NOT NULL,
    CONSTRAINT pk_airline      PRIMARY KEY (airline_id),
    CONSTRAINT uq_airline_code UNIQUE (airline_code),
    CONSTRAINT uq_airline_name UNIQUE (airline_name)
);

-- -------------------------------------------------------------
-- 3. Flight
-- -------------------------------------------------------------
CREATE TABLE Flight (
    flight_id        INT            NOT NULL AUTO_INCREMENT,
    airline_id       INT            NOT NULL,
    flight_number    VARCHAR(10)    NOT NULL,
    departure_city   VARCHAR(50)    NOT NULL,
    arrival_city     VARCHAR(50)    NOT NULL,
    departure_time   DATETIME       NOT NULL,
    arrival_time     DATETIME       NOT NULL,
    base_price       DECIMAL(10,2)  NOT NULL,
    available_seats  INT            NOT NULL,
    CONSTRAINT pk_flight             PRIMARY KEY (flight_id),
    CONSTRAINT fk_flight_airline     FOREIGN KEY (airline_id)
        REFERENCES Airline (airline_id) ON DELETE RESTRICT,
    CONSTRAINT uq_flight_number_time UNIQUE (flight_number, departure_time),
    CONSTRAINT chk_flight_times      CHECK (arrival_time > departure_time),
    CONSTRAINT chk_flight_cities     CHECK (departure_city <> arrival_city),
    CONSTRAINT chk_flight_price      CHECK (base_price > 0),
    CONSTRAINT chk_flight_seats      CHECK (available_seats >= 0)
);

-- -------------------------------------------------------------
-- 4. Hotel
-- -------------------------------------------------------------
CREATE TABLE Hotel (
    hotel_id        INT           NOT NULL AUTO_INCREMENT,
    hotel_name      VARCHAR(100)  NOT NULL,
    street_address  VARCHAR(150)  NOT NULL,
    city            VARCHAR(50)   NOT NULL,
    star_rating     INT           NOT NULL,
    phone           VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_hotel          PRIMARY KEY (hotel_id),
    CONSTRAINT uq_hotel_address  UNIQUE (street_address, city),
    CONSTRAINT chk_hotel_stars   CHECK (star_rating BETWEEN 1 AND 5)
);

-- -------------------------------------------------------------
-- 5. Room
-- -------------------------------------------------------------
CREATE TABLE Room (
    room_id          INT            NOT NULL AUTO_INCREMENT,
    hotel_id         INT            NOT NULL,
    room_number      VARCHAR(10)    NOT NULL,
    room_type        VARCHAR(20)    NOT NULL,
    price_per_night  DECIMAL(10,2)  NOT NULL,
    max_guests       INT            NOT NULL,
    CONSTRAINT pk_room            PRIMARY KEY (room_id),
    CONSTRAINT fk_room_hotel      FOREIGN KEY (hotel_id)
        REFERENCES Hotel (hotel_id) ON DELETE CASCADE,
    CONSTRAINT uq_room_number     UNIQUE (hotel_id, room_number),
    CONSTRAINT chk_room_type      CHECK (room_type IN ('Single', 'Double', 'Suite', 'Deluxe')),
    CONSTRAINT chk_room_price     CHECK (price_per_night > 0),
    CONSTRAINT chk_room_guests    CHECK (max_guests > 0)
);

-- -------------------------------------------------------------
-- 6. Booking
-- -------------------------------------------------------------
CREATE TABLE Booking (
    booking_id      INT            NOT NULL AUTO_INCREMENT,
    customer_id     INT            NOT NULL,
    booking_date    DATE           NOT NULL,
    booking_status  VARCHAR(20)    NOT NULL,
    total_amount    DECIMAL(10,2)  NOT NULL,
    CONSTRAINT pk_booking          PRIMARY KEY (booking_id),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id)
        REFERENCES Customer (customer_id) ON DELETE CASCADE,
    CONSTRAINT chk_booking_status  CHECK (booking_status IN ('Pending', 'Confirmed', 'Cancelled')),
    CONSTRAINT chk_booking_total   CHECK (total_amount >= 0)
);

-- -------------------------------------------------------------
-- 7. Flight_Booking (M:N between Booking and Flight)
-- -------------------------------------------------------------
CREATE TABLE Flight_Booking (
    booking_id      INT          NOT NULL,
    flight_id       INT          NOT NULL,
    num_passengers  INT          NOT NULL,
    seat_class      VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_flight_booking  PRIMARY KEY (booking_id, flight_id),
    CONSTRAINT fk_fb_booking      FOREIGN KEY (booking_id)
        REFERENCES Booking (booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_flight       FOREIGN KEY (flight_id)
        REFERENCES Flight (flight_id) ON DELETE RESTRICT,
    CONSTRAINT chk_fb_passengers  CHECK (num_passengers > 0),
    CONSTRAINT chk_fb_seat_class  CHECK (seat_class IN ('Economy', 'Business', 'First'))
);

-- -------------------------------------------------------------
-- 8. Hotel_Booking (M:N between Booking and Room)
-- -------------------------------------------------------------
CREATE TABLE Hotel_Booking (
    booking_id      INT   NOT NULL,
    room_id         INT   NOT NULL,
    check_in_date   DATE  NOT NULL,
    check_out_date  DATE  NOT NULL,
    num_guests      INT   NOT NULL,
    CONSTRAINT pk_hotel_booking  PRIMARY KEY (booking_id, room_id),
    CONSTRAINT fk_hb_booking     FOREIGN KEY (booking_id)
        REFERENCES Booking (booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_hb_room        FOREIGN KEY (room_id)
        REFERENCES Room (room_id) ON DELETE RESTRICT,
    CONSTRAINT chk_hb_dates      CHECK (check_out_date > check_in_date),
    CONSTRAINT chk_hb_guests     CHECK (num_guests > 0)
);

-- -------------------------------------------------------------
-- 9. Payment
-- -------------------------------------------------------------
CREATE TABLE Payment (
    payment_id      INT            NOT NULL AUTO_INCREMENT,
    booking_id      INT            NOT NULL,
    amount          DECIMAL(10,2)  NOT NULL,
    payment_date    DATETIME       NOT NULL,
    payment_method  VARCHAR(20)    NOT NULL,
    payment_status  VARCHAR(20)    NOT NULL,
    CONSTRAINT pk_payment          PRIMARY KEY (payment_id),
    CONSTRAINT fk_payment_booking  FOREIGN KEY (booking_id)
        REFERENCES Booking (booking_id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_amount  CHECK (amount > 0),
    CONSTRAINT chk_payment_method  CHECK (payment_method IN ('Credit Card', 'Debit Card', 'PayPal', 'Bank Transfer')),
    CONSTRAINT chk_payment_status  CHECK (payment_status IN ('Pending', 'Completed', 'Refunded', 'Failed'))
);

