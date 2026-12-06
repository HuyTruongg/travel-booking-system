package com.travelbooking.controller;

import com.travelbooking.dao.BookingDao;
import com.travelbooking.dao.PaymentDao;
import com.travelbooking.model.BookingForm;
import com.travelbooking.service.BookingService;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
public class BookingController {
    private final BookingDao bookings;
    private final PaymentDao payments;
    private final BookingService service;

    public BookingController(BookingDao bookings, PaymentDao payments, BookingService service) {
        this.bookings = bookings;
        this.payments = payments;
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String list(Model model) {
        model.addAttribute("bookings", bookings.findAll());
        return "bookings";
    }

    @GetMapping("/bookings/new")
    public String newBooking(
            @RequestParam(name = "flightId", required = false) Integer flightId,
            @RequestParam(name = "passengers", required = false) Integer passengers,
            @RequestParam(name = "roomId", required = false) Integer roomId,
            @RequestParam(name = "checkIn", required = false) String checkIn,
            @RequestParam(name = "checkOut", required = false) String checkOut,
            @RequestParam(name = "guests", required = false) Integer guests,
            Model model) {

        // Pre-fill the form with whatever the search page sent (all optional)
        BookingForm form = new BookingForm();
        if (flightId != null) {
            form.flightId = flightId;
        }
        if (passengers != null && passengers > 0) {
            form.passengers = passengers;
        }
        if (roomId != null) {
            form.roomId = roomId;
        }
        if (guests != null && guests > 0) {
            form.guests = guests;
        }
        try {
            if (checkIn != null && !checkIn.isBlank()) {
                form.checkIn = LocalDate.parse(checkIn);
            }
            if (checkOut != null && !checkOut.isBlank()) {
                form.checkOut = LocalDate.parse(checkOut);
            }
        } catch (Exception e) {
            // Bad date in the URL: leave the dates empty and let the user pick them
        }

        model.addAttribute("form", form);
        return form(model, null);
    }

    private String form(Model model, Integer id) {
        model.addAttribute("bookingId", id);
        model.addAttribute("customers", bookings.customers());
        model.addAttribute("flights", bookings.flights());
        model.addAttribute("rooms", bookings.rooms());
        return "booking-form";
    }

    @GetMapping("/bookings/{id}")
    public String detail(@PathVariable int id, Model model) {
        model.addAttribute("booking", bookings.find(id, false));
        model.addAttribute("flights", bookings.bookedFlights(id));
        model.addAttribute("rooms", bookings.bookedRooms(id));
        model.addAttribute("payments", payments.findByBooking(id));
        model.addAttribute("methods", BookingService.METHODS);
        return "booking-detail";
    }

    @GetMapping("/bookings/{id}/edit")
    public String edit(@PathVariable int id, Model model, RedirectAttributes flash) {
        var b = bookings.find(id, false);
        var flights = bookings.bookedFlights(id);
        var rooms = bookings.bookedRooms(id);
        if (!"Pending".equals(b.get("booking_status")) || payments.hasCompleted(id) || flights.size() > 1
                || rooms.size() > 1) {
            flash.addFlashAttribute("error",
                    "Only unpaid, pending bookings with at most one flight and one room can be edited.");
            return "redirect:/bookings/" + id;
        }
        var f = new BookingForm();
        f.customerId = ((Number) b.get("customer_id")).intValue();
        if (!flights.isEmpty()) {
            var row = flights.get(0);
            f.flightId = ((Number) row.get("flight_id")).intValue();
            f.passengers = ((Number) row.get("num_passengers")).intValue();
            f.seatClass = (String) row.get("seat_class");
        }
        if (!rooms.isEmpty()) {
            var row = rooms.get(0);
            f.roomId = ((Number) row.get("room_id")).intValue();
            f.checkIn = LocalDate.parse(row.get("check_in_date").toString());
            f.checkOut = LocalDate.parse(row.get("check_out_date").toString());
            f.guests = ((Number) row.get("num_guests")).intValue();
        }
        model.addAttribute("form", f);
        return form(model, id);
    }

    @PostMapping("/bookings")
    public String create(@ModelAttribute("form") BookingForm f, BindingResult binding, Model model,
            RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("error", "Enter valid numbers and dates.");
            return form(model, null);
        }
        try {
            int id = service.create(f);
            flash.addFlashAttribute("message", "Booking created. Record payment to confirm it.");
            return "redirect:/bookings/" + id;
        } catch (IllegalArgumentException | DataAccessException ex) {
            model.addAttribute("error", message(ex));
            return form(model, null);
        }
    }

    @PostMapping("/bookings/{id}/edit")
    public String update(@PathVariable int id, @ModelAttribute("form") BookingForm f, BindingResult binding,
            Model model, RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("error", "Enter valid numbers and dates.");
            return form(model, id);
        }
        try {
            service.modify(id, f);
            flash.addFlashAttribute("message", "Booking updated and total recalculated.");
            return "redirect:/bookings/" + id;
        } catch (IllegalArgumentException | DataAccessException ex) {
            model.addAttribute("error", message(ex));
            return form(model, id);
        }
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable int id, RedirectAttributes flash) {
        try {
            service.cancel(id);
            flash.addFlashAttribute("message",
                    "Booking cancelled. Seats released and completed payments marked refunded.");
        } catch (IllegalArgumentException | DataAccessException ex) {
            flash.addFlashAttribute("error", message(ex));
        }
        return "redirect:/bookings/" + id;
    }

    @PostMapping("/bookings/{id}/pay")
    public String pay(@PathVariable int id, @RequestParam String method, RedirectAttributes flash) {
        try {
            service.pay(id, method);
            flash.addFlashAttribute("message", "Payment recorded. Booking confirmed.");
        } catch (IllegalArgumentException | DataAccessException ex) {
            flash.addFlashAttribute("error", message(ex));
        }
        return "redirect:/bookings/" + id;
    }

    private String message(Exception ex) {
        return ex instanceof IllegalArgumentException ? ex.getMessage()
                : "Database operation failed. No changes were saved. Please try again.";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String missing(IllegalArgumentException ex, RedirectAttributes flash) {
        flash.addFlashAttribute("error", ex.getMessage());
        return "redirect:/bookings";
    }

    @ExceptionHandler(DataAccessException.class)
    public String databaseError(Model model) {
        model.addAttribute("error",
                "Cannot connect to the database. Start MySQL and check local.properties, then refresh this page.");
        model.addAttribute("bookings", java.util.List.of());
        return "bookings";
    }
}
