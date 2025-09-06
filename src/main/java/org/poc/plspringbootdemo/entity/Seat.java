package org.poc.plspringbootdemo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Seat {
    private String seatNumber;
    private String booked;
    private String owner;

}
