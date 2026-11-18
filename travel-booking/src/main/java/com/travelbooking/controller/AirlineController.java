package com.travelbooking.controller;

import com.travelbooking.service.AirlineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.sql.SQLException;

@Controller
public class AirlineController {
    private final AirlineService airlineService;

    public AirlineController(AirlineService airlineService) {
        this.airlineService = airlineService;
    }

    @GetMapping("/airlines")
    public String listAirlines(Model model) throws SQLException {
        model.addAttribute("airlines", airlineService.getAllAirlines());
        return "airlines";   // → templates/airlines.html
    }
}