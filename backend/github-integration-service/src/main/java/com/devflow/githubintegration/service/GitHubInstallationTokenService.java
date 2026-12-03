package com.devflow.githubintegration.service;

import java.io.IOException;

import com.devflow.githubintegration.dto.InstallationTokenResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GitHubInstallationTokenService {

    private final GitHubAppJwtService jwtService;
    private final RestClient restClient;

    @Value("${github.app.installation-id}")
    private String installationId;

    public GitHubInstallationTokenService(
            GitHubAppJwtService jwtService,
            RestClient.Builder restClientBuilder) {

        this.jwtService = jwtService;
        this.restClient = restClientBuilder.build();
    }

    public InstallationTokenResponse createInstallationToken()
            throws IOException {

        String appJwt = jwtService.generateAppJwt();

        return restClient.post()
                .uri(
                    "https://api.github.com/app/installations/{installationId}/access_tokens",
                    installationId
                )
                .header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + appJwt
                )
                .header(
                    HttpHeaders.ACCEPT,
                    "application/vnd.github+json"
                )
                .header(
                    "X-GitHub-Api-Version",
                    "2022-11-28"
                )
                .retrieve()
                .body(InstallationTokenResponse.class);
    }
}
