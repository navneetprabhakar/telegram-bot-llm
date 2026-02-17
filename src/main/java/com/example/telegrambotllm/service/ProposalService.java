package com.example.telegrambotllm.service;

import com.example.telegrambotllm.tools.WriteCodeRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProposalService {

    private final Map<String, WriteCodeRequest> pendingProposals = new ConcurrentHashMap<>();

    public String createProposal(WriteCodeRequest request) {
        String proposalId = UUID.randomUUID().toString().substring(0, 8); // Short ID for easier typing
        pendingProposals.put(proposalId, request);
        return proposalId;
    }

    public WriteCodeRequest getProposal(String proposalId) {
        return pendingProposals.get(proposalId);
    }

    public void rejectProposal(String proposalId) {
        pendingProposals.remove(proposalId);
    }

    public boolean approveProposal(String proposalId) throws IOException {
        WriteCodeRequest request = pendingProposals.remove(proposalId);
        if (request == null) {
            return false;
        }

        Path path = Paths.get(request.filePath());
        // Ensure parent directories exist
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, request.codeContent());
        return true;
    }
}
