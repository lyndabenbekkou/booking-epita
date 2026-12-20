package io.github.lyndabenbekkou.booking.creelhouse.domain.port;

import java.util.List;

import io.github.lyndabenbekkou.booking.creelhouse.domain.entity.Booking;

public interface BookingRepository {

  List<Booking> findAll();
  Booking save(Booking booking);
  
}