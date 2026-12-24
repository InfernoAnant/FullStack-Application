package com.admitflow.Application.Controller;

import com.admitflow.Application.DTO.DocumentResponse;
import com.admitflow.Application.Entity.DocumentType;
import com.admitflow.Application.Service.DocumentService;
import com.admitflow.Common.ApiResponse;
import com.admitflow.Exception.GeneralException;
import com.admitflow.Security.Auth.Model.UserData;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<ApiResponse<DocumentResponse>> upload(
            @AuthenticationPrincipal UserData actor,
            @PathVariable Long applicationId,
            @RequestParam DocumentType docType,
            @RequestParam MultipartFile file) throws GeneralException, IOException {
        DocumentResponse saved = documentService.upload(applicationId, docType, file.getBytes(), actor);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document uploaded", saved));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('APPLICANT','OFFICE_STAFF','ADMIN_STAFF','ADMISSIONS_IN_CHARGE','PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> list(
            @AuthenticationPrincipal UserData actor,
            @PathVariable Long applicationId) throws GeneralException {
        return ResponseEntity.ok(ApiResponse.ok(documentService.list(applicationId, actor)));
    }
}