
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.entity.Document;
import com.miraclesoft.miracleaiassist.entity.User;
import com.miraclesoft.miracleaiassist.exception.ResourceNotFoundException;
import com.miraclesoft.miracleaiassist.repository.DocumentRepository;
import com.miraclesoft.miracleaiassist.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    private final String uploadDirectory;
    private final long maxFileSize;
    private final Set<String> allowedExtensions;

    public DocumentService(
            DocumentRepository documentRepository,
            UserRepository userRepository,

            @Value("${app.storage.upload-dir:uploads}")
            String uploadDirectory,

            @Value("${app.storage.max-file-size:10485760}")
            long maxFileSize,

            @Value("${app.storage.allowed-extensions:pdf,doc,docx,txt,md,csv,xlsx,pptx,png,jpg,jpeg}")
            String allowedExtensions) {

        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.uploadDirectory = uploadDirectory;
        this.maxFileSize = maxFileSize;

        this.allowedExtensions = Arrays.stream(
                        allowedExtensions.split(","))
                .map(String::trim)
                .map(extension -> extension.toLowerCase(Locale.ROOT))
                .filter(extension -> !extension.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public Document uploadDocument(MultipartFile file, String email) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    "File size exceeds the allowed limit.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || !isAllowedFile(originalName)) {
            throw new IllegalArgumentException(
                    "Unsupported document format.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        Path filePath = null;

        try {

            Path directory = Paths.get(uploadDirectory)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(directory);

            String safeOriginalName =
                    Paths.get(originalName).getFileName().toString();

            String storedName =
                    UUID.randomUUID() + "_" + safeOriginalName;

            filePath = directory.resolve(storedName).normalize();

            if (!filePath.startsWith(directory)) {
                throw new IllegalArgumentException(
                        "Invalid file path.");
            }

            Files.copy(file.getInputStream(), filePath);

            Document document = new Document();

            document.setUser(user);
            document.setFileName(safeOriginalName);
            document.setFileType(getExtension(safeOriginalName));
            document.setFileSize(file.getSize());
            document.setStoragePath(filePath.toString());
            document.setSourceType(
                    Document.SourceType.LOCAL_UPLOAD);
            document.setProcessingStatus(
                    Document.ProcessingStatus.PENDING);

            return documentRepository.save(document);

        } catch (IOException | RuntimeException exception) {

            if (filePath != null) {
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }

            if (exception instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            throw new IllegalStateException(
                    "Unable to store uploaded document.",
                    exception);
        }
    }

    @Transactional(readOnly = true)
    public List<Document> getUserDocuments(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        return documentRepository.findByUser(user);
    }

    @Transactional(readOnly = true)
    public Document getDocumentForAnalysis(
            Long documentId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        Document document = documentRepository
                .findByIdAndUser(documentId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document not found or access denied."));

        if (document.getSourceType()
                != Document.SourceType.LOCAL_UPLOAD) {

            throw new IllegalArgumentException(
                    "Only locally uploaded documents are supported.");
        }

        if (document.getStoragePath() == null) {
            throw new ResourceNotFoundException(
                    "Document storage path is missing.");
        }

        Path path = Paths.get(document.getStoragePath())
                .toAbsolutePath()
                .normalize();

        if (!Files.isRegularFile(path)) {
            throw new ResourceNotFoundException(
                    "Uploaded document file does not exist.");
        }

        return document;
    }

    public void deleteDocument(Long documentId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        Document document = documentRepository
                .findByIdAndUser(documentId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document not found."));

        try {

            if (document.getStoragePath() != null) {
                Files.deleteIfExists(
                        Paths.get(document.getStoragePath()));
            }

            documentRepository.delete(document);

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to delete uploaded document.",
                    exception);
        }
    }

    private boolean isAllowedFile(String fileName) {
        return allowedExtensions.contains(getExtension(fileName));
    }

    private String getExtension(String fileName) {

        int index = fileName.lastIndexOf('.');

        if (index == -1) {
            return "";
        }

        return fileName.substring(index + 1)
                .toLowerCase(Locale.ROOT);
    }
}
