package org.poc.plspringbootdemo.controller;

import lombok.AllArgsConstructor;
import org.poc.plspringbootdemo.dto.BookingResult;
import org.poc.plspringbootdemo.service.SeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seats")
@AllArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping("/{id}/book")
    public ResponseEntity<?> book(@PathVariable Integer id, @RequestParam String owner) throws InterruptedException {
        BookingResult bookingResult = seatService.bookSeat(id, owner);
        if(bookingResult.success) return ResponseEntity.ok(bookingResult.message);
        return ResponseEntity.status(409).body(bookingResult.message);
    }
}
