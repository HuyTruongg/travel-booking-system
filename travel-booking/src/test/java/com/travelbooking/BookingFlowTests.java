package com.travelbooking;

import com.travelbooking.model.BookingForm;
import com.travelbooking.service.BookingService;
import com.travelbooking.dao.BookingDao;
import com.travelbooking.dao.PaymentDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/** Runs against local MySQL. Every test transaction is rolled back, including successful operations. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingFlowTests {
    @Autowired BookingService service;
    @Autowired BookingDao bookings;
    @Autowired PaymentDao payments;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager manager;

    @org.springframework.beans.factory.annotation.Value("${local.server.port}") int port;

    @Test void allPagesRenderIncludingEditAndMissingBooking() throws Exception {
        int pending=jdbc.queryForObject("SELECT MIN(booking_id) FROM Booking WHERE booking_status='Pending'",Integer.class);
        var client=java.net.http.HttpClient.newBuilder().followRedirects(java.net.http.HttpClient.Redirect.NORMAL).build();
        for (String path : java.util.List.of("/", "/bookings", "/bookings/new", "/bookings/"+pending, "/bookings/"+pending+"/edit", "/airlines", "/bookings/2147483647")) {
            var response=client.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://localhost:"+port+path)).GET().build(),java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(200,response.statusCode(),path);
            assertFalse(response.body().contains("Cannot connect to the database"),path);
            assertFalse(response.body().contains("Whitelabel Error"),path);
        }
    }

    private BookingForm flightForm() {
        var f = new BookingForm();
        f.customerId=jdbc.queryForObject("SELECT MIN(customer_id) FROM Customer",Integer.class);
        var ids=jdbc.queryForList("SELECT flight_id FROM Flight WHERE departure_time>CURRENT_TIMESTAMP AND available_seats>=3 ORDER BY flight_id LIMIT 1",Integer.class);
        assertFalse(ids.isEmpty(), "These integration tests need one future flight with three seats.");
        f.flightId=ids.getFirst();
        return f;
    }
    private void rollback(Runnable task) {
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            try { task.run(); } finally { status.setRollbackOnly(); }
        });
    }
    private int seats(int id) {
        return jdbc.queryForObject("SELECT available_seats FROM Flight WHERE flight_id=?",Integer.class,id);
    }
    @Test void createModifyPayAndCancel() {
        rollback(() -> {
            var f=flightForm(); int available=seats(f.flightId);
            int id=service.create(f);
            assertEquals(available-1,seats(f.flightId));
            f.passengers=2; f.seatClass="Business";
            service.modify(id,f);
            assertEquals(available-2,seats(f.flightId));
            BigDecimal base=jdbc.queryForObject("SELECT base_price FROM Flight WHERE flight_id=?",BigDecimal.class,f.flightId);
            assertEquals(0,base.multiply(BigDecimal.valueOf(4)).compareTo((BigDecimal)bookings.find(id,false).get("total_amount")));
            service.pay(id,"Credit Card");
            assertEquals("Confirmed",bookings.find(id,false).get("booking_status"));
            assertEquals(1,payments.findByBooking(id).size());
            assertThrows(IllegalArgumentException.class,() -> service.pay(id,"PayPal"));
            assertThrows(IllegalArgumentException.class,() -> service.modify(id,f));
            service.cancel(id);
            assertEquals("Cancelled",bookings.find(id,false).get("booking_status"));
            assertEquals("Refunded",payments.findByBooking(id).getFirst().get("payment_status"));
            assertEquals(available,seats(f.flightId));
            assertThrows(IllegalArgumentException.class,() -> service.cancel(id));
            assertEquals(available,seats(f.flightId));
        });
    }
    @Test void roomOverlapAndCapacityAreValidated() {
        rollback(() -> {
            var f=flightForm(); f.flightId=null;
            f.roomId=jdbc.queryForObject("SELECT MIN(room_id) FROM Room",Integer.class);
            f.checkIn=LocalDate.now().plusYears(10); f.checkOut=f.checkIn.plusDays(2);
            int id=service.create(f);
            assertThrows(IllegalArgumentException.class,() -> service.create(f));
            service.cancel(id);
            int replacement=service.create(f);
            assertEquals("Pending",bookings.find(replacement,false).get("booking_status"));
            f.checkIn=f.checkOut; f.checkOut=f.checkIn.plusDays(1);
            f.guests=Integer.MAX_VALUE;
            assertThrows(IllegalArgumentException.class,() -> service.create(f));
        });
    }
    @Test void rejectedModificationRollsBackReleasedSeatsAndBooking() {
        var f=flightForm(); int before=seats(f.flightId);
        int count=jdbc.queryForObject("SELECT COUNT(*) FROM Booking",Integer.class);
        rollback(() -> {
            int id=service.create(f);
            f.passengers=Integer.MAX_VALUE;
            assertThrows(IllegalArgumentException.class,() -> service.modify(id,f));
        });
        assertEquals(before,seats(f.flightId));
        assertEquals(count,jdbc.queryForObject("SELECT COUNT(*) FROM Booking",Integer.class));
    }
    @Test void missingItemsDatesAndInvalidMethodAreRejected() {
        rollback(() -> {
            var f=flightForm(); int id=service.create(f);
            assertThrows(IllegalArgumentException.class,() -> service.pay(id,"Cash"));
            assertEquals(0,payments.findByBooking(id).size());
            f.flightId=null;
            assertThrows(IllegalArgumentException.class,() -> service.create(f));
            f.roomId=jdbc.queryForObject("SELECT MIN(room_id) FROM Room",Integer.class);
            f.checkIn=LocalDate.now().plusYears(10); f.checkOut=f.checkIn;
            assertThrows(IllegalArgumentException.class,() -> service.create(f));
        });
    }
}
