package ma.eventpro.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.PromotionCreateRequest;
import ma.eventpro.dto.response.PromotionResponse;
import ma.eventpro.entity.*;
import ma.eventpro.exception.*;
import ma.eventpro.mapper.PromotionMapper;
import ma.eventpro.repository.EvenementRepostory;
import ma.eventpro.repository.PromotionRepository;
import ma.eventpro.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PromotionService {
    private final PromotionRepository promotionRepository;
    private final EvenementRepostory evenementRepostory;
    private final PromotionMapper promotionMapper;
    private final UserRepository userRepository;

    @Transactional
    public PromotionResponse createPromotion(PromotionCreateRequest request , String email){
        Organisateur organisateur = getAuthenticatedOrganisateur(email);
        Evenement evenement = evenementRepostory.findById(request.getEvenementId())
                    .orElseThrow(() -> new EventNotFound("Evenement not found"));
        if (!evenement.getOrganisateur().getId().equals(organisateur.getId())) {
            throw new AccessDeniedException("Cette réservation ne vous appartient pas");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("date de fin doit étre après la date de début");
        }
        String code = request.getCode().trim();
        if (promotionRepository.existsByCode(code)) {
            throw new ConflictException("Ce code promo existe déja : " + code);
        }
        Promotion promotion = promotionMapper.toEntity(request);
        promotion.setCode(code);
        promotion.setEvenement(evenement);


        return promotionMapper.toResponse(promotionRepository.save(promotion));
    }

    @Transactional
    public PromotionResponse getByCode(String code) {
        Promotion promotion = promotionRepository.findByCode(code).
                orElseThrow(()->new PromotionNotFound("Promotion Not Found"));
        return promotionMapper.toResponse(promotion);
    }

    @Transactional
    public Promotion validatePromotion(String code, Long evenementId) {
        Promotion promotion = promotionRepository.findByCode(code).
                orElseThrow(()->new PromotionNotFound("Promotion Not Found"));
        if (!isValid(promotion)) {
            throw new ValidationException("Code promo expiré ou limite d'utilisation atteinte");
        }
        if (promotion.getEvenement() != null && !promotion.getEvenement().getId().equals(evenementId)) {
            throw new ValidationException("Ce code promo ne s'applique pas à cet événement");
        }
        return promotion;
    }

    public boolean isValid(Promotion promotion) {
        LocalDateTime today = LocalDateTime.now();
        boolean inPeriod = !today.isBefore(promotion.getStartDate()) && !today.isAfter(promotion.getEndDate());
        boolean limitOk = promotion.getUsageCount() < promotion.getUsageLimit();
        return inPeriod && limitOk;
    }

    private Organisateur getAuthenticatedOrganisateur(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!(user instanceof Organisateur organisateur)) {
            throw new AccessDeniedException("Seul un organisateur peut effectuer cette action");
        }
        return organisateur;
    }

}
