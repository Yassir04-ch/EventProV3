package ma.eventpro.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.CategorieBilletRequest;
import ma.eventpro.dto.request.CategorieBilletUpdateRequest;
import ma.eventpro.dto.response.CategorieBilletResponse;
import ma.eventpro.entity.CategorieBillet;
import ma.eventpro.entity.Evenement;
import ma.eventpro.entity.Organisateur;
import ma.eventpro.entity.enums.EventStatus;
import ma.eventpro.exception.CategorieBilletNotFound;
import ma.eventpro.exception.EventNotFound;
import ma.eventpro.exception.OrganisateurNotFound;
import ma.eventpro.exception.ValidationException;
import ma.eventpro.mapper.CategorieBilletMapper;
import ma.eventpro.repository.CategorieBilletRepository;
import ma.eventpro.repository.EvenementRepostory;
import ma.eventpro.repository.OrganisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategorieBilletService {
    private final CategorieBilletRepository categorieBilletRepository;
    private final EvenementRepostory evenementRepostory;
    private final CategorieBilletMapper categorieBilletMapper;
    private final OrganisateurRepository organisateurRepository;

    @Transactional
    public CategorieBilletResponse addCategorie(Long eventId, String email, CategorieBilletRequest request) {
        Evenement evenement = evenementRepostory.findById(eventId)
                .orElseThrow(() -> new EventNotFound("evenemnet not found"));
        Organisateur organisateur = getAuthenticatedOrganisateur(email);
        if (!evenement.getOrganisateur().getId().equals(organisateur.getId())) {
            throw new AccessDeniedException("Cet événement n'appartient pas à cet organisateur");
        }
        if (evenement.getStatus() != EventStatus.DRAFT) {
            throw new ValidationException("Impossible d'ajouter une catégorie à cet événement");
        }
        CategorieBillet categorie = categorieBilletMapper.toEntity(request);
        categorie.setEvenement(evenement);
        CategorieBillet saved = categorieBilletRepository.save(categorie);

        return categorieBilletMapper.toResponse(saved);
    }

    @Transactional
    public CategorieBilletResponse updateCategorie(Long id , String email , CategorieBilletUpdateRequest request){
        CategorieBillet categorie = categorieBilletRepository.findById(id)
                .orElseThrow(() -> new CategorieBilletNotFound("Catégorie introuvable"));
        Organisateur organisateur = getAuthenticatedOrganisateur(email);
        Evenement evenement = categorie.getEvenement();
        if (!evenement.getOrganisateur().getId().equals(organisateur.getId())) {
            throw new AccessDeniedException("Cette catégorie n'appartient pas à ce organisateur");
        }
        if (evenement.getStatus() != EventStatus.DRAFT) {
            throw new ValidationException("impossible de modifier une catégorie d'un événement non brouillon");
        }
        if (request.getQuantiteTotale() != null && request.getQuantiteTotale() < categorie.getPlacesReservees()) {
            throw new ValidationException("La quantité totale ne peut pas étre inférieure aux places déjà réservées");
        }
        categorieBilletMapper.updateEntity(request,categorie);
        return categorieBilletMapper.toResponse(categorie);
    }

    private Organisateur getAuthenticatedOrganisateur(String email) {
        return organisateurRepository.findByEmail(email)
                .orElseThrow(() -> new OrganisateurNotFound("Organisateur not found"));
    }
}
