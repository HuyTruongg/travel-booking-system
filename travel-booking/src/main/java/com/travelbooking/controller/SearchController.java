package com.travelbooking.controller;

import com.travelbooking.model.FlightSearchResult;
import com.travelbooking.service.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.sql.SQLException;
import java.util.List;

@Controller
public class SearchController {
    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/flights/search")
    public String searchFlights(
            // Reads the form values from the URL
            @RequestParam(name = "from", required = false) String from,
            @RequestParam(name = "to", required = false) String to,
            @RequestParam(name = "date", required = false) String date,
            @RequestParam(name = "passengers", defaultValue = "1") int passengers,
            @RequestParam(name = "sort", defaultValue = "price") String sort,
            Model model) throws SQLException {

        // Send the inputs back so the form stays filled in
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("date", date);
        model.addAttribute("passengers", passengers);
        model.addAttribute("sort", sort);

        // First visit (no form submitted yet): just show the empty form
        if (from == null) {
            return "flight-search";
        }

        String error = searchService.checkFlightSearch(from, to, date, passengers);
        if (error != null) {
            model.addAttribute("error", error);
            return "flight-search";
        }

        List<FlightSearchResult> flights = searchService.searchFlights(from, to, date, passengers, sort);
        model.addAttribute("flights", flights);
        return "flight-search";
    }
}