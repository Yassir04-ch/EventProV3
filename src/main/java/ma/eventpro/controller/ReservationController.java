package ma.eventpro.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.ReservationCreateRequest;
import ma.eventpro.dto.response.ReservationResponse;
import ma.eventpro.service.ReservationService;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations" , description = "Gestion des reservations")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationCreateRequest request , Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createReservation(request , authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id , Authentication authentication){
        return ResponseEntity.ok(reservationService.getById(id , authentication));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id , Authentication authentication){
        return ResponseEntity.ok(reservationService.cancelReservation(id ,authentication));
    }

    @GetMapping("/MyReservations")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(Authentication authentication){
        return ResponseEntity.ok(reservationService.getMyReservations(authentication.getName()));
    }
}
