package ma.eventpro.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.EventCreateRequest;
import ma.eventpro.dto.request.EventUpdateRequest;
import ma.eventpro.dto.response.EvenementResponse;
import ma.eventpro.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Evenements" ,description = "Gestion des evenements")
public class EventController {
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EvenementResponse> createEvent(@Valid @RequestBody EventCreateRequest request , Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request , authentication.getName()));
    }

    @PutMapping("/{id}/publish")
    public ResponseEntity<EvenementResponse> publishEvent(@PathVariable Long id , Authentication authentication){
        return ResponseEntity.ok(eventService.publishEvent(id ,authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EvenementResponse> getEvent(@PathVariable Long id){
        return ResponseEntity.ok(eventService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<EvenementResponse>> getPublishedEvents() {
        return ResponseEntity.ok(eventService.getPublishedEvents());
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> annulerEvent(@PathVariable Long id , Authentication authentication){
        eventService.annulerEvent(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/Modifier")
    public ResponseEntity<EvenementResponse> updateEvent(@PathVariable Long id , Authentication authentication , @RequestBody EventUpdateRequest request){
        return ResponseEntity.ok(eventService.updateEvent(id, authentication.getName() , request));
    }

    @GetMapping("/MyEvent")
    public ResponseEntity<List<EvenementResponse>> getMyEvent(Authentication authentication){
        return ResponseEntity.ok(eventService.getMyEvent(authentication.getName()));
    }
}
