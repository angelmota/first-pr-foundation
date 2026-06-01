package org.firstprfoundation.web.dto;

public record PresignUploadResponse(String assetKey, String uploadUrl, String publicUrl) {
}
