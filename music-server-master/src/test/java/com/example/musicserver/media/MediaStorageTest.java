package com.example.musicserver.media;

import static com.example.musicserver.media.MediaStorage.Kind.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.file.*;

class MediaStorageTest {
    @TempDir Path root;

    @Test
    void rollbackRemovesOnlyTheNewFile() throws Exception {
        MediaStorage storage = new MediaStorage(root.toString());
        var image = new MockMultipartFile("file", "../cover.JPG", "image/jpeg", new byte[] {1, 2});
        var saved = storage.save(IMAGE, image);
        assertTrue(saved.matches("/file/image/[0-9a-f-]+[.]jpg"));
        TransactionSynchronizationManager.initSynchronization();
        try {
            var upload = storage.save(IMAGE, image);
            assertNotEquals(saved, upload);
            assertTrue(Files.exists(root.resolve(upload.substring(6))));
            for (var listener : TransactionSynchronizationManager.getSynchronizations())
                listener.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            assertFalse(Files.exists(root.resolve(upload.substring(6))));
            assertTrue(Files.exists(root.resolve(saved.substring(6))));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void rejectsInvalidTypeWrongExtensionAndEmptyFile() {
        var storage = new MediaStorage(root.toString());
        assertThrows(IllegalArgumentException.class, () -> MediaStorage.Kind.parse("../music"));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        storage.save(
                                MUSIC,
                                new MockMultipartFile(
                                        "file", "pic.png", "image/png", new byte[] {1})));
        assertThrows(
                IllegalArgumentException.class,
                () -> storage.save(IMAGE, new MockMultipartFile("file", new byte[0])));
    }
}
