package com.dhaman.campusplacement.candidate;

import com.dhaman.campusplacement.common.DuplicateResourceException;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CandidateService {
    private final CandidateRepository candidates;

    public CandidateService(CandidateRepository candidates) { this.candidates = candidates; }

    public CandidateResponse create(CandidateRequest request) {
        if (candidates.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("A candidate with this email already exists");
        }
        Candidate candidate = new Candidate(request.fullName(), request.email(),
                request.phone(), request.graduationYear());
        return CandidateResponse.from(candidates.save(candidate));
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> findAll() {
        return candidates.findAll().stream().map(CandidateResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateResponse findById(Long id) {
        return CandidateResponse.from(getCandidate(id));
    }

    public CandidateResponse update(Long id, CandidateRequest request) {
        Candidate candidate = getCandidate(id);
        if (candidates.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("A candidate with this email already exists");
        }
        candidate.update(request.fullName(), request.email(), request.phone(), request.graduationYear());
        return CandidateResponse.from(candidates.save(candidate));
    }

    private Candidate getCandidate(Long id) {
        return candidates.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Candidate", id));
    }
}
