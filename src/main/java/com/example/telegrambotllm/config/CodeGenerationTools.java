package com.example.telegrambotllm.config;

import com.example.telegrambotllm.service.ProposalService;
import com.example.telegrambotllm.tools.WriteCodeRequest;
import com.example.telegrambotllm.tools.WriteCodeResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class CodeGenerationTools {

    private final ProposalService proposalService;

    public CodeGenerationTools(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @Bean
    @Description("Propose a code change or new file. The code will not be written immediately but will be submitted for user review.")
    public Function<WriteCodeRequest, WriteCodeResponse> writeCode() {
        return request -> {
            String proposalId = proposalService.createProposal(request);
            return new WriteCodeResponse(proposalId, "PENDING_REVIEW",
                    "Code proposal created with ID: " + proposalId + ". Please ask the user to review and approve it.");
        };
    }
}
