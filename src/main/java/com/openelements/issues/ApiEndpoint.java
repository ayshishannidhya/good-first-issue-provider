package com.openelements.issues;

import com.openelements.issues.data.Contributor;
import com.openelements.issues.data.Issue;
import com.openelements.issues.services.GitHubCache;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Good First Issue API", description = "Endpoints for querying good first issues, contributors, and repository statistics")
public class ApiEndpoint {

    private final static Logger log = org.slf4j.LoggerFactory.getLogger(ApiEndpoint.class);

    private final GitHubCache issueCache;

    public ApiEndpoint(@NonNull final GitHubCache issueCache) {
        this.issueCache = Objects.requireNonNull(issueCache, "issueCache must not be null");
    }

    @Operation(summary = "Get all contributors",
            description = "Returns a set of all contributors across the configured repositories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of contributors")
    @GetMapping("/api/v2/contributors")
    public Set<Contributor> getContributors() {
        log.info("Getting contributors");
        return issueCache.getContributors();
    }

    @Operation(summary = "Get contributor count",
            description = "Returns the total number of contributors across all configured repositories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the contributor count")
    @GetMapping("/api/v2/contributors/count")
    public long getContributorCount() {
        log.info("Getting contributors count");
        return issueCache.getContributors().size();
    }

    @Operation(summary = "Get issues",
            description = "Returns a filtered set of issues from configured repositories. "
                    + "Supports filtering by assignment status, closed status, labels, and programming languages.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of issues")
    @GetMapping("/api/v2/issues")
    public Set<Issue> getIssues(
            @Parameter(description = "Filter by assignment status (true = assigned, false = unassigned)")
            @RequestParam(name = "isAssigned", required = false) Boolean isAssigned,
            @Parameter(description = "Filter by closed status (true = closed, false = open)")
            @RequestParam(name = "isClosed", required = false) Boolean isClosed,
            @Parameter(description = "Filter issues that contain all of the specified labels")
            @RequestParam(name = "filteredLabels", required = false) Set<String> filteredLabels,
            @Parameter(description = "Exclude issues that contain any of the specified labels")
            @RequestParam(name = "excludedLabels", required = false) Set<String> excludedLabels,
            @Parameter(description = "Filter issues by repository programming languages")
            @RequestParam(name = "filteredLanguages", required = false) Set<String> filteredLanguages) {
        log.info(
                "Getting issues with filters - isAssigned: {}, isClosed: {}, filteredLabels: {}, excludedLabels: {}, filteredLanguages: {}",
                isAssigned, isClosed, filteredLabels, excludedLabels, filteredLanguages);
        return issueCache.getAllIssues().stream()
                .filter(issue -> isAssigned == null || issue.isAssigned() == isAssigned)
                .filter(issue -> isClosed == null || issue.isClosed() == isClosed)
                .filter(issue -> filteredLabels == null || filteredLabels.isEmpty() || issue.labels()
                        .containsAll(filteredLabels))
                .filter(issue -> excludedLabels == null || excludedLabels.isEmpty() || issue.labels().stream()
                        .noneMatch(excludedLabels::contains))
                .filter(issue -> filteredLanguages == null || filteredLanguages.isEmpty() || issue.repository()
                        .languages().containsAll(filteredLanguages))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Operation(summary = "Get issue count",
            description = "Returns the total count of issues matching the specified filters")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the issue count")
    @GetMapping("/api/v2/issues/count")
    public long getIssuesCount(
            @Parameter(description = "Filter by assignment status (true = assigned, false = unassigned)")
            @RequestParam(name = "isAssigned", required = false) Boolean isAssigned,
            @Parameter(description = "Filter by closed status (true = closed, false = open)")
            @RequestParam(name = "isClosed", required = false) Boolean isClosed,
            @Parameter(description = "Filter issues that contain all of the specified labels")
            @RequestParam(name = "filteredLabels", required = false) Set<String> filteredLabels,
            @Parameter(description = "Exclude issues that contain any of the specified labels")
            @RequestParam(name = "excludedLabels", required = false) Set<String> excludedLabels,
            @Parameter(description = "Filter issues by repository programming languages")
            @RequestParam(name = "filteredLanguages", required = false) Set<String> filteredLanguages) {
        return getIssues(isAssigned, isClosed, filteredLabels, excludedLabels, filteredLanguages).size();
    }

    @Operation(summary = "Get total stars count",
            description = "Returns the sum of stars across all configured repositories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the total stars count")
    @GetMapping("/api/v2/repositories/stars")
    public long getStarsCount() {
        return issueCache.getRepositories().stream().mapToLong(repo -> repo.stars()).sum();
    }

    @Operation(summary = "Get repository count",
            description = "Returns the total number of configured repositories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the repository count")
    @GetMapping("/api/v2/repositories/count")
    public long getRepositoryCount() {
        return issueCache.getRepositories().size();
    }
}
