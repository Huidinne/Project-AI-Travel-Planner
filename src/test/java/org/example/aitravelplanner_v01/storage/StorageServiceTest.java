package org.example.aitravelplanner_v01.storage;

import org.example.aitravelplanner_v01.service.impl.StorageServiceImpl;
import org.example.aitravelplanner_v01.storage.config.StorageProperties;
import org.example.aitravelplanner_v01.storage.provider.LocalStorageProvider;
import org.example.aitravelplanner_v01.storage.provider.StorageProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StorageServiceTest {

    @Mock
    private LocalStorageProvider localStorageProvider;

    private StorageProperties storageProperties;
    private StorageServiceImpl storageService;

    @BeforeEach
    void setUp() {
        storageProperties = new StorageProperties();
        storageProperties.setActiveProvider("LOCAL");

        when(localStorageProvider.getProviderName()).thenReturn("LOCAL");
        storageService = new StorageServiceImpl(storageProperties, List.of(localStorageProvider));
    }

    @Test
    @DisplayName("storeFile should delegate to active LocalStorageProvider strategy")
    void storeFile_ShouldDelegateToActiveStrategy() {
        InputStream stream = new ByteArrayInputStream("test file content".getBytes());
        when(localStorageProvider.store(eq(stream), eq("photo.jpg"), eq("image/jpeg")))
                .thenReturn("/uploads/photo_123.jpg");

        String url = storageService.storeFile(stream, "photo.jpg", "image/jpeg");

        assertEquals("/uploads/photo_123.jpg", url);
        verify(localStorageProvider, times(1)).store(stream, "photo.jpg", "image/jpeg");
    }

    @Test
    @DisplayName("deleteFile should delegate deletion to active LocalStorageProvider strategy")
    void deleteFile_ShouldDelegateToActiveStrategy() {
        storageService.deleteFile("/uploads/photo_123.jpg");
        verify(localStorageProvider, times(1)).delete("/uploads/photo_123.jpg");
    }
}
