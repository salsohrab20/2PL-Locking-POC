package org.poc.plspringbootdemo.service;

import lombok.AllArgsConstructor;
import org.poc.plspringbootdemo.dto.BookingResult;
import org.poc.plspringbootdemo.dto.SeatDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SeatService {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<SeatDTO> SEAT_MAPPER = new RowMapper<SeatDTO>() {
        @Override
        public SeatDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            SeatDTO seatDTO = new SeatDTO();
            seatDTO.id = rs.getInt("id");
            seatDTO.seatNumber=rs.getString("seat_number");
            seatDTO.booked=rs.getBoolean("booked");
            seatDTO.owner=rs.getString("owner");
            return seatDTO;
        }
    };

    @Transactional
    public BookingResult bookSeat(int seatId, String owner) throws InterruptedException {
        String selectForUpdate = "SELECT id, seat_number, booked, owner FROM seats WHERE id = ? FOR UPDATE";
        Optional<SeatDTO> seatOpt = jdbcTemplate.query(selectForUpdate, SEAT_MAPPER, seatId)
                .stream().findFirst();

        Thread.sleep(1000);
        if(seatOpt.isEmpty()){
            return BookingResult.notFound();
        }

        SeatDTO seat = seatOpt.get();
        if(seat.booked){
            return BookingResult.alreadyBooked(seat.owner);
        }

        String sqlUpdate = "UPDATE seats SET booked=true, owner=? WHERE id=?";
        int rows = jdbcTemplate.update(sqlUpdate, owner, seatId);
        if(rows ==0)
        {
            // Shouldn't normally happen if select succeeded, but handle gracefully
            return new BookingResult(false, "Failed to book (concurrent modification?)");
        }
        return BookingResult.successBooked(seat.seatNumber);
    }
}
