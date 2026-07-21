package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.service.StorageService;
import org.example.aitravelplanner_v01.storage.config.StorageProperties;
import org.example.aitravelplanner_v01.storage.provider.StorageProvider;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of {@link StorageService} using the Strategy Pattern to dynamically resolve
 * the target storage provider at runtime.
 */
@Service
public class StorageServiceImpl implements StorageService {

    private final StorageProperties storageProperties;
    private final Map<String, StorageProvider> providerMap;

    public StorageServiceImpl(StorageProperties storageProperties, List<StorageProvider> providers) {
        this.storageProperties = storageProperties;
        this.providerMap = providers.stream()
                .collect(Collectors.toMap(p -> p.getProviderName().toUpperCase(), p -> p));
    }

    @Override
    public String storeFile(InputStream inputStream, String originalFilename, String contentType) {
        StorageProvider provider = getActiveProvider();
        return provider.store(inputStream, originalFilename, contentType);
    }

    @Override
    public void deleteFile(String fileUrl) {
        StorageProvider provider = getActiveProvider();
        provider.delete(fileUrl);
    }

    private StorageProvider getActiveProvider() {
        String active = storageProperties.getActiveProvider();
        String key = (active != null && !active.isBlank()) ? active.toUpperCase() : "LOCAL";
        StorageProvider provider = providerMap.get(key);
        if (provider == null) {
            throw new ResourceNotFoundException("Active Storage Provider '" + active + "' not registered or supported. Available providers: " + providerMap.keySet());
        }
        return provider;
    }
}
