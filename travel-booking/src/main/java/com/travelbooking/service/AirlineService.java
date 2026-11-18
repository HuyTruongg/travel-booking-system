package com.travelbooking.service;

import com.travelbooking.dao.AirlineDao;
import com.travelbooking.model.Airline;
import org.springframework.stereotype.Service;
import java.sql.SQLException;
import java.util.List;

@Service
public class AirlineService {
    private final AirlineDao airlineDao;

    public AirlineService(AirlineDao airlineDao) {
        this.airlineDao = airlineDao;
    }

    public List<Airline> getAllAirlines() throws SQLException {
        return airlineDao.findAll();
    }
}