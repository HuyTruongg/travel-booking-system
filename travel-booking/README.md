# Travel Booking — CS157A

## Run on this Mac

1. Start MySQL (Workbench is the database viewer; it does not start the Java website):

   ```sh
   sudo /usr/local/mysql/support-files/mysql.server start
   ```

   Enter your **Mac login password** if prompted. If MySQL is already running, leave it running.

2. Double-click `run.command` in this folder, or run `./run.command` in Terminal. The shortcut also checks MySQL and asks for your Mac password to start it if needed.
3. Wait for `Started TravelBookingApplication`, then open <http://localhost:8080/bookings>.
4. Keep the server window open. Control+C stops the website; your database records remain saved.

Java 25 is required. The first launch downloads Maven and dependencies into the ignored `.local-runtime` directory.

Database credentials belong in `local.properties` (ignored by Git). See `local.properties.example`. This Mac uses the separate `travel_booking_cs157a` database. Neither the launcher nor the application recreates or reseeds it. **Do not run the original schema.sql against an existing database: it includes DROP DATABASE.**

If the browser says it cannot connect, rerun `run.command`. If the page says it cannot connect to the database, start MySQL and check `local.properties`.

## Part B: bookings and payments

- `/bookings`: list existing bookings and open details.
- `/bookings/new`: choose an existing customer, one optional flight and one optional room (at least one required).
- Details: edit an unpaid Pending booking, record full payment, or cancel it.
- Flight pricing: base price × passengers × class multiplier (Economy 1, Business 2, First 3).
- Hotel pricing: price per night × number of nights.
- Creating a Pending booking reserves seats and the room dates. Editing recalculates the total.
- Paying changes Pending to Confirmed and records a Completed payment. The booking lock prevents duplicate payment.
- Cancellation restores reserved seats, releases room availability, marks Completed payments Refunded, and keeps booking history. Repeated cancellation is rejected.
- Payments and refunds are **simulated database records**, with no external payment service or card collection.
- No sign-in is implemented in Part B. This is a local class demo; account handling belongs to Part C.
- Existing bookings with multiple flights or rooms can be viewed, paid, and cancelled. The simple editor supports at most one of each and refuses to truncate larger bookings.

### Implementation

`BookingController` handles routes and forms. `BookingService` validates inputs and coordinates SQL transactions. `BookingDao` and `PaymentDao` use Spring JDBC (`JdbcTemplate`) with parameterized SQL; there is no ORM.

Transaction boundaries cover booking creation/modification, inventory updates, payment and cancellation. `SELECT ... FOR UPDATE` locks the booking for payment/cancellation, the flight for seat changes, and the room before availability checks. Failed operations roll back. Forms show validation errors and retain entered values; database failures show a simple message without exposing SQL or credentials.

## Tests

With MySQL running and `local.properties` configured:

```sh
MAVEN_USER_HOME="$PWD/.local-runtime/maven" sh mvnw -B -ntp "-Dmaven.repo.local=$PWD/.local-runtime/repository" test
```

The integration tests cover create/edit/pay/cancel, pricing and seat restoration, duplicate payment/cancellation, room overlaps and capacity, invalid dates, and rollback after an invalid edit. They require sample customers and a future flight with three available seats. Test transactions roll back; no existing bookings are deleted. AUTO_INCREMENT numbers may have gaps after tests.
