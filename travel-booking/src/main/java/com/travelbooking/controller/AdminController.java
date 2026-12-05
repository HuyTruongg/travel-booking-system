package com.travelbooking.controller;

import com.travelbooking.service.AdminService;
import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin")
    public String adminPage(Model model) {
        loadData(model);
        return "admin";
    }

    @PostMapping("/admin/airlines/save")
    public String saveAirline(
            @RequestParam(required = false) Integer id,
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String country,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.saveAirline(id, code, name, country);
            redirectAttributes.addFlashAttribute("message", "Airline saved successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not save airline.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/airlines/delete")
    public String deleteAirline(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteAirline(id);
            redirectAttributes.addFlashAttribute("message", "Airline deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "This airline cannot be deleted because it is being used by a flight."
            );
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/flights/save")
    public String saveFlight(
            @RequestParam(required = false) Integer id,
            @RequestParam int airlineId,
            @RequestParam String flightNumber,
            @RequestParam String departureCity,
            @RequestParam String arrivalCity,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime departureTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime arrivalTime,
            @RequestParam BigDecimal basePrice,
            @RequestParam int availableSeats,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.saveFlight(
                    id,
                    airlineId,
                    flightNumber,
                    departureCity,
                    arrivalCity,
                    departureTime,
                    arrivalTime,
                    basePrice,
                    availableSeats
            );

            redirectAttributes.addFlashAttribute("message", "Flight saved successfully.");
        } catch (DataAccessException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not save flight.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/flights/delete")
    public String deleteFlight(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteFlight(id);
            redirectAttributes.addFlashAttribute("message", "Flight deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "This flight cannot be deleted because it is being used by a booking."
            );
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/hotels/save")
    public String saveHotel(
            @RequestParam(required = false) Integer id,
            @RequestParam String hotelName,
            @RequestParam String address,
            @RequestParam String city,
            @RequestParam int starRating,
            @RequestParam String phone,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.saveHotel(
                    id,
                    hotelName,
                    address,
                    city,
                    starRating,
                    phone
            );

            redirectAttributes.addFlashAttribute("message", "Hotel saved successfully.");
        } catch (DataAccessException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not save hotel.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/hotels/delete")
    public String deleteHotel(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteHotel(id);
            redirectAttributes.addFlashAttribute("message", "Hotel deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "This hotel cannot be deleted because it has rooms or bookings."
            );
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/rooms/save")
    public String saveRoom(
            @RequestParam(required = false) Integer id,
            @RequestParam int hotelId,
            @RequestParam String roomNumber,
            @RequestParam String roomType,
            @RequestParam BigDecimal pricePerNight,
            @RequestParam int maxGuests,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.saveRoom(
                    id,
                    hotelId,
                    roomNumber,
                    roomType,
                    pricePerNight,
                    maxGuests
            );

            redirectAttributes.addFlashAttribute("message", "Room saved successfully.");
        } catch (DataAccessException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not save room.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/rooms/delete")
    public String deleteRoom(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteRoom(id);
            redirectAttributes.addFlashAttribute("message", "Room deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "This room cannot be deleted because it is being used by a booking."
            );
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/customers/delete")
    public String deleteCustomer(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("message", "Customer deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not delete customer.");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/bookings/delete")
    public String deleteBooking(
            @RequestParam int id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.deleteBooking(id);
            redirectAttributes.addFlashAttribute("message", "Booking deleted successfully.");
        } catch (DataAccessException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not delete booking.");
        }

        return "redirect:/admin";
    }

    private void loadData(Model model) {
        model.addAttribute("airlines", adminService.findAllAirlines());
        model.addAttribute("flights", adminService.findAllFlights());
        model.addAttribute("hotels", adminService.findAllHotels());
        model.addAttribute("rooms", adminService.findAllRooms());
        model.addAttribute("customers", adminService.findAllCustomers());
        model.addAttribute("bookings", adminService.findAllBookings());
    }
}