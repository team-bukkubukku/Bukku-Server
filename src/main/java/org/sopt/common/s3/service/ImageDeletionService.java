package org.sopt.common.s3.service;

import org.sopt.common.config.S3Properties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageDeletionService {
	private static final String IMAGE_PREFIX = "images/";

	private final S3Client s3Client;
	private final S3Properties properties;

	public void deleteImage(String imageKey) {
		validateImageKey(imageKey);

		s3Client.deleteObject(DeleteObjectRequest.builder()
			.bucket(properties.bucket())
			.key(imageKey)
			.build());
	}

	public void deleteImageAfterCommit(String imageKey) {
		validateImageKey(imageKey);
		if (!TransactionSynchronizationManager.isActualTransactionActive()
			|| !TransactionSynchronizationManager.isSynchronizationActive()) {
			throw new IllegalStateException("Image deletion requires an active transaction");
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				try {
					deleteImage(imageKey);
				} catch (RuntimeException exception) {
					log.error("Failed to delete image from S3: {}", imageKey, exception);
				}
			}
		});
	}

	private void validateImageKey(String imageKey) {
		if (imageKey == null || imageKey.isBlank() || !imageKey.startsWith(IMAGE_PREFIX)
			|| imageKey.contains("..")) {
			throw new IllegalArgumentException("Invalid image key");
		}
	}
}
