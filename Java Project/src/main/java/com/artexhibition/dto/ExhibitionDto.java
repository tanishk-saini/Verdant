package com.artexhibition.dto;

import com.artexhibition.model.ExhibitionStatus;
import com.artexhibition.model.SubmissionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ExhibitionDto {

    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        private String curatorStatement;
        @NotBlank(message = "Cover image URL is required")
        private String coverImageUrl;
        @NotNull(message = "Start date is required")
        private LocalDateTime startDate;
        @NotNull(message = "End date is required")
        private LocalDateTime endDate;
        private ExhibitionStatus status = ExhibitionStatus.UPCOMING;
        private String locationType = "Virtual Online Hall";

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCuratorStatement() { return curatorStatement; }
        public void setCuratorStatement(String curatorStatement) { this.curatorStatement = curatorStatement; }
        public String getCoverImageUrl() { return coverImageUrl; }
        public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
        public LocalDateTime getStartDate() { return startDate; }
        public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
        public ExhibitionStatus getStatus() { return status; }
        public void setStatus(ExhibitionStatus status) { this.status = status; }
        public String getLocationType() { return locationType; }
        public void setLocationType(String locationType) { this.locationType = locationType; }
    }

    public static class SubmissionRequest {
        @NotNull(message = "Exhibition ID is required")
        private Long exhibitionId;
        @NotNull(message = "Artwork ID is required")
        private Long artworkId;
        private String curatorNotes;

        public Long getExhibitionId() { return exhibitionId; }
        public void setExhibitionId(Long exhibitionId) { this.exhibitionId = exhibitionId; }
        public Long getArtworkId() { return artworkId; }
        public void setArtworkId(Long artworkId) { this.artworkId = artworkId; }
        public String getCuratorNotes() { return curatorNotes; }
        public void setCuratorNotes(String curatorNotes) { this.curatorNotes = curatorNotes; }
    }

    public static class SubmissionModerationRequest {
        @NotNull(message = "Status is required (APPROVED or REJECTED)")
        private SubmissionStatus status;
        private String curatorNotes;

        public SubmissionStatus getStatus() { return status; }
        public void setStatus(SubmissionStatus status) { this.status = status; }
        public String getCuratorNotes() { return curatorNotes; }
        public void setCuratorNotes(String curatorNotes) { this.curatorNotes = curatorNotes; }
    }
}
