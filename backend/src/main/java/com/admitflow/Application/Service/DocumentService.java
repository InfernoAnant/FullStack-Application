package com.admitflow.Application.Service;

import com.admitflow.Application.DTO.DocumentResponse;
import com.admitflow.Application.Entity.ApplicantDocument;
import com.admitflow.Application.Entity.DocumentStatus;
import com.admitflow.Application.Entity.DocumentType;
import com.admitflow.Application.Repo.DocumentRepo;
import com.admitflow.Exception.GeneralException;
import com.admitflow.Security.Auth.Model.UserData;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DocumentService {

    private final ApplicationService applicationService;
    private final DocumentRepo documentRepo;
    private final DocumentStorage storage;

    public DocumentService(ApplicationService applicationService, DocumentRepo documentRepo,
            DocumentStorage storage) {
        this.applicationService = applicationService;
        this.documentRepo = documentRepo;
        this.storage = storage;
    }

    @Transactional
    public DocumentResponse upload(Long applicationId, DocumentType docType, byte[] content, UserData actor)
            throws GeneralException {
        applicationService.findById(applicationId, actor); // 404 unless this is their own application

        for (ApplicantDocument latest : latestOfEachType(applicationId)) {
            if (latest.getDocType() == docType && latest.getStatus() != DocumentStatus.REJECTED) {
                throw new GeneralException("409:This document is already uploaded");
            }
        }

        String fileRef = storage.save(content);
        return DocumentResponse.from(documentRepo.save(new ApplicantDocument(applicationId, docType, fileRef)));
    }

    public List<DocumentResponse> list(Long applicationId, UserData actor) throws GeneralException {
        applicationService.findById(applicationId, actor);
        return latestOfEachType(applicationId).stream().map(DocumentResponse::from).toList();
    }

    // Old rejected uploads stay in the table; only the newest of each type counts
    private Collection<ApplicantDocument> latestOfEachType(Long applicationId) {
        Map<DocumentType, ApplicantDocument> latest = new EnumMap<>(DocumentType.class);
        for (ApplicantDocument document : documentRepo.findByApplicationIdOrderByDocIdAsc(applicationId)) {
            latest.put(document.getDocType(), document);
        }
        return latest.values();
    }
}