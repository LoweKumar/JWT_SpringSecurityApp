package com.example.videorental.controller;

import com.example.videorental.model.Video;
import com.example.videorental.model.Rental;
import com.example.videorental.model.User;
import com.example.videorental.repository.VideoRepository;
import com.example.videorental.repository.RentalRepository;
import com.example.videorental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private UserRepository userRepository;

    // List videos - authenticated users
    @GetMapping
    public List<Video> listVideos() {
        return videoRepository.findAll();
    }

    // ADMIN only - create video
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Video createVideo(@RequestBody Video v) {
        return videoRepository.save(v);
    }

    // ADMIN only - update
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> updateVideo(@PathVariable Long id, @RequestBody Video v) {
        Optional<Video> opt = videoRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Video not found"));
        }
        Video existing = opt.get();
        existing.setTitle(v.getTitle());
        existing.setDirector(v.getDirector());
        existing.setGenre(v.getGenre());
        existing.setAvailable(v.isAvailable());
        videoRepository.save(existing);
        return ResponseEntity.ok(existing);
    }

    // ADMIN only - delete
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> deleteVideo(@PathVariable Long id) {
        Optional<Video> opt = videoRepository.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Video not found"));
        }
        videoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Rent a video - any authenticated user (CUSTOMER or ADMIN)
    @PostMapping("/{id}/rent")
    public ResponseEntity<?> rentVideo(@PathVariable("id") Long videoId,
                                       @AuthenticationPrincipal UserDetails userDetails) {
        Optional<Video> optV = videoRepository.findById(videoId);
        if (!optV.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Video not found"));
        }
        Video video = optV.get();
        if (!video.isAvailable()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","Video not available"));
        }
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","User not found"));
        }
        List<Rental> active = rentalRepository.findByUserAndActiveTrue(user);
        if (active.size() >= 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","Maximum active rentals (2) reached"));
        }
        Rental r = new Rental();
        r.setUser(user);
        r.setVideo(video);
        r.setRentedAt(LocalDateTime.now());
        r.setActive(true);
        rentalRepository.save(r);
        video.setAvailable(false);
        videoRepository.save(video);
        return ResponseEntity.ok(Map.of("message","Video rented successfully","rentalId", r.getId()));
    }

    // Return a video
    @PostMapping("/{id}/return")
    public ResponseEntity<?> returnVideo(@PathVariable("id") Long videoId,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        Optional<Video> optV = videoRepository.findById(videoId);
        if (!optV.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Video not found"));
        }
        Video video = optV.get();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","User not found"));
        }
        List<Rental> rentals = rentalRepository.findByUserAndActiveTrue(user);
        Optional<Rental> optRental = rentals.stream().filter(r -> r.getVideo().getId().equals(videoId)).findFirst();
        if (!optRental.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","No active rental found for this user and video"));
        }
        Rental r = optRental.get();
        r.setReturnedAt(LocalDateTime.now());
        r.setActive(false);
        rentalRepository.save(r);
        video.setAvailable(true);
        videoRepository.save(video);
        return ResponseEntity.ok(Map.of("message","Video returned successfully" ));
    }
}
