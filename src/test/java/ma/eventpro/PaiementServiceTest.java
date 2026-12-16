package ma.eventpro;

import ma.eventpro.dto.request.PaiementCreateRequest;
import ma.eventpro.dto.response.BilletResponse;
import ma.eventpro.dto.response.PaiementResponse;
import ma.eventpro.entity.*;
import ma.eventpro.entity.enums.ReservationStatus;
import ma.eventpro.exception.ConflictException;
import ma.eventpro.exception.ReservationExpired;
import ma.eventpro.exception.ReservationNotFound;
import ma.eventpro.exception.ValidationException;
import ma.eventpro.mapper.BilletMapper;
import ma.eventpro.mapper.PaiementMapper;
import ma.eventpro.repository.BilletRepository;
import ma.eventpro.repository.PaiementRepository;
import ma.eventpro.repository.ReservationRepository;
import ma.eventpro.repository.UserRepository;
import ma.eventpro.service.PaiementService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private PaiementRepository paiementRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private BilletRepository billetRepository;

    @Mock
    private PaiementMapper paiementMapper;

    @Mock
    private BilletMapper billetMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PaiementCreateRequest request;

    @InjectMocks
    private PaiementService paiementService;

    private Reservation reservation;
    private Client client;
    private CategorieBillet categorie;
    private LigneReservation ligne;
    private PaiementResponse paiementResponse;
    private BilletResponse billetResponse;
    private Authentication ownerAuth;

    @BeforeEach
    void setUp() {

        client = new Client();
        client.setEmail("client@example.com");

        reservation = new Reservation();
        reservation.setClient(client);
        reservation.setTotalAmount(new BigDecimal("200.00"));
        reservation.setStatus(ReservationStatus.PENDING_PAYMENT);
        reservation.setLines(new ArrayList<>());

        categorie = new CategorieBillet();
        categorie.setId(1L);

        ligne = new LigneReservation();
        ligne.setId(1L);
        ligne.setCategorieBillet(categorie);
        ligne.setQuantity(2);

        paiementResponse = new PaiementResponse();
        billetResponse = new BilletResponse();

        ownerAuth = new UsernamePasswordAuthenticationToken(
                "client@example.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENT")));
    }

    @Test
    void createPaiementSuccessfully() {

        Long reservationId = 1L;

        reservation.setLines(List.of(ligne));

        when(request.getReservationId()).thenReturn(reservationId);
        when(request.getAmount()).thenReturn(new BigDecimal("200.00"));

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        when(billetRepository.save(any(Billet.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(billetMapper.toResponse(any(Billet.class)))
                .thenReturn(billetResponse);

        when(paiementRepository.save(any(Paiement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(paiementMapper.toResponse(any(Paiement.class)))
                .thenReturn(paiementResponse);

        PaiementResponse result = paiementService.createPaiement(request, ownerAuth);

        assertNotNull(result);
        assertSame(paiementResponse, result);

        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());

        assertNotNull(result.getBillets());
        assertEquals(2, result.getBillets().size());

        verify(reservationRepository).findById(reservationId);
        verify(billetRepository, times(2)).save(any(Billet.class));
        verify(paiementRepository).save(any(Paiement.class));
        verify(paiementMapper).toResponse(any(Paiement.class));
    }

    @Test
    void createPaiementWhenReservationNotFound() {

        Long reservationId = 1L;

        when(request.getReservationId()).thenReturn(reservationId);

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ReservationNotFound.class,
                () -> paiementService.createPaiement(request, ownerAuth)
        );

        verify(reservationRepository).findById(reservationId);
        verify(paiementRepository, never()).save(any(Paiement.class));
    }

    @Test
    void createPaiementWhenAccessDenied() {

        Long reservationId = 1L;

        Authentication otherAuth = new UsernamePasswordAuthenticationToken(
                "autre@example.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENT")));

        when(request.getReservationId()).thenReturn(reservationId);

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                AccessDeniedException.class,
                () -> paiementService.createPaiement(request, otherAuth)
        );

        verify(paiementRepository, never()).save(any(Paiement.class));
        verify(billetRepository, never()).save(any(Billet.class));
    }

    @Test
    void createPaiementWhenReservationExpired() {

        Long reservationId = 1L;

        reservation.setStatus(ReservationStatus.EXPIRED);

        when(request.getReservationId()).thenReturn(reservationId);

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                ReservationExpired.class,
                () -> paiementService.createPaiement(request, ownerAuth)
        );

        verify(paiementRepository, never()).save(any(Paiement.class));
    }

    @Test
    void createPaiementWhenReservationStatusIsNotPendingPayment() {

        Long reservationId = 1L;

        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(request.getReservationId()).thenReturn(reservationId);

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                ConflictException.class,
                () -> paiementService.createPaiement(request, ownerAuth)
        );

        verify(paiementRepository, never()).save(any(Paiement.class));
    }

    @Test
    void createPaiementWhenAmountIsIncorrect() {

        Long reservationId = 1L;

        when(request.getReservationId()).thenReturn(reservationId);
        when(request.getAmount()).thenReturn(new BigDecimal("150.00"));

        when(reservationRepository.findById(reservationId))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                ValidationException.class,
                () -> paiementService.createPaiement(request, ownerAuth)
        );

        assertEquals(ReservationStatus.PENDING_PAYMENT, reservation.getStatus());

        verify(paiementRepository, never()).save(any(Paiement.class));
        verify(billetRepository, never()).save(any(Billet.class));
    }

    @Test
    void addBilletsSuccessfully() {

        ligne.setQuantity(2);
        reservation.setLines(List.of(ligne));

        when(billetRepository.save(any(Billet.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(billetMapper.toResponse(any(Billet.class)))
                .thenReturn(billetResponse);

        List<BilletResponse> result = paiementService.addBillets(reservation);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(billetRepository, times(2)).save(any(Billet.class));
        verify(billetMapper, times(2)).toResponse(any(Billet.class));
    }

    @Test
    void addBilletsWhenQuantityIsZero() {

        ligne.setQuantity(0);
        reservation.setLines(List.of(ligne));

        List<BilletResponse> result = paiementService.addBillets(reservation);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(billetRepository, never()).save(any(Billet.class));
        verify(billetMapper, never()).toResponse(any(Billet.class));
    }

    @Test
    void addBilletsWhenReservationHasNoLines() {

        reservation.setLines(new ArrayList<>());

        List<BilletResponse> result = paiementService.addBillets(reservation);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(billetRepository);
        verifyNoInteractions(billetMapper);
    }
}
