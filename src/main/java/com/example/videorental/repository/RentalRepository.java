package com.example.videorental.repository;

import com.example.videorental.model.Rental;
import com.example.videorental.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserAndActiveTrue(User user);
    List<Rental> findByUser(User user);
}
