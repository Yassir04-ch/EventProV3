package ma.eventpro.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.*;
import ma.eventpro.dto.response.UtilisateurResponse;
import ma.eventpro.entity.*;
import ma.eventpro.exception.ConflictException;
import ma.eventpro.exception.ResourceNotFoundException;
import ma.eventpro.mapper.UtilisateurMapper;
import ma.eventpro.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UtilisateurService {
    private final UserRepository userRepository;
    private final UtilisateurMapper utilisateurMapper;
    private final PasswordEncoder passwordEncoder;

    private void checkEmailAvailable(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Cet email est déja utilisé");
        }
    }

    @Transactional
    public UtilisateurResponse createClient(ClientCreateRequest request){
        checkEmailAvailable(request.getEmail());
        Client client = utilisateurMapper.toEntity(request);
        client.setPassword(hashPassword(request.getPassword()));
        return utilisateurMapper.toClientResponse(userRepository.save(client));
    }

    @Transactional
    public UtilisateurResponse createOrganisateur(OrganisateurCreateRequest request){
        checkEmailAvailable(request.getEmail());
        Organisateur organisateur = utilisateurMapper.toEntity(request);
        organisateur.setPassword(hashPassword(request.getPassword()));
        return utilisateurMapper.toOrganisateurResponse(userRepository.save(organisateur));
    }

    @Transactional
    public UtilisateurResponse createAdministrateur(AdministrateurCreateRequest request){
        checkEmailAvailable(request.getEmail());
        Administrateur administrateur = utilisateurMapper.toEntity(request);
        administrateur.setPassword(hashPassword(request.getPassword()));
        return utilisateurMapper.toAdministrateurResponce(userRepository.save(administrateur));
    }

    @Transactional
    public UtilisateurResponse createAgentControle(AgentControleCreateRequest request){
        checkEmailAvailable(request.getEmail());
        AgentControle agentControle = utilisateurMapper.toEntity(request);
        agentControle.setPassword(hashPassword(request.getPassword()));
        return utilisateurMapper.toAgentControleResponce( userRepository.save(agentControle));
    }

    @Transactional
    public UtilisateurResponse getById(UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur not found"));
        if(user instanceof Client client){
            return utilisateurMapper.toClientResponse(client);
        }
        if(user instanceof Organisateur organisateur){
            return utilisateurMapper.toOrganisateurResponse(organisateur);
        }
        if(user instanceof Administrateur administrateur){
            return utilisateurMapper.toAdministrateurResponce(administrateur);
        }
        if(user instanceof AgentControle agentControle){
            return utilisateurMapper.toAgentControleResponce(agentControle);
        }
        throw new IllegalStateException("Type utilisateur non reconnu");
    }

    @Transactional
    public UtilisateurResponse updateProfile(UUID id, UtilisateurUpdateRequest request) {
        User utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (request.getEmail() != null && userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new ConflictException("Cet émail est déja utilisé");
            }
        if (utilisateur instanceof Client client) {
            utilisateurMapper.updateUtilisateur(request, client);
            return utilisateurMapper.toClientResponse(client);
        }
        if (utilisateur instanceof Organisateur organisateur) {
            utilisateurMapper.updateUtilisateur(request, organisateur);
            return utilisateurMapper.toOrganisateurResponse(organisateur);
        }
        if (utilisateur instanceof Administrateur administrateur) {
            utilisateurMapper.updateUtilisateur(request, administrateur);
            return utilisateurMapper.toAdministrateurResponce(administrateur);
        }
        if (utilisateur instanceof AgentControle agentControle) {
            utilisateurMapper.updateUtilisateur(request, agentControle);
            return utilisateurMapper.toAgentControleResponce(agentControle);
        }
        throw new IllegalStateException("Type utilisateur non reconnu");
    }

    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }
}
