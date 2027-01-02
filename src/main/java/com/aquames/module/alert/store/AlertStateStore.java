package com.aquames.module.alert.store;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 预警个人状态存储：按“用户ID|预警键”保存已读/忽略状态。
 * <p>不新增数据库表，默认持久化到运行目录 data/alert-state.json；
 * 忽略状态默认 24 小时后自动失效；文件读写失败时降级为进程内状态，不影响业务查询。
 */
@Component
public class AlertStateStore {

    private static final Logger log = LoggerFactory.getLogger(AlertStateStore.class);

    public static final String STATUS_ACK = "ACK";
    public static final String STATUS_IGNORED = "IGNORED";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Path stateFile;
    private final Map<String, Entry> states = new HashMap<>();

    public AlertStateStore(@Value("${aquames.alert.state-file:data/alert-state.json}") String stateFile) {
        this.stateFile = Paths.get(stateFile).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void load() {
        synchronized (states) {
            if (!Files.exists(stateFile)) {
                return;
            }
            try {
                Map<String, Entry> loaded = objectMapper.readValue(stateFile.toFile(), new TypeReference<Map<String, Entry>>() {
                });
                states.clear();
                if (loaded != null) {
                    long now = System.currentTimeMillis();
                    for (Map.Entry<String, Entry> e : loaded.entrySet()) {
                        Entry entry = e.getValue();
                        if (entry == null || entry.getUpdatedAt() <= 0) {
                            continue;
                        }
                        // 超过 30 天的历史个人状态视为失效，避免文件无限增长
                        if (now - entry.getUpdatedAt() > 30L * 24 * 3600 * 1000) {
                            continue;
                        }
                        states.put(e.getKey(), entry);
                    }
                }
            } catch (Exception e) {
                log.warn("加载预警状态文件失败（将使用内存状态）：{}，{}", stateFile, e.getMessage());
            }
        }
    }

    public Entry get(long userId, String alertKey) {
        String storeKey = storeKey(userId, alertKey);
        synchronized (states) {
            Entry entry = states.get(storeKey);
            if (entry == null) {
                return null;
            }
            long now = System.currentTimeMillis();
            if (STATUS_IGNORED.equals(entry.getStatus())
                    && (entry.getIgnoreUntil() == null || entry.getIgnoreUntil() <= now)) {
                states.remove(storeKey);
                persistQuietly();
                return null;
            }
            return entry.copy();
        }
    }

    public void ack(long userId, String alertKey) {
        synchronized (states) {
            Entry entry = new Entry();
            entry.setStatus(STATUS_ACK);
            entry.setUpdatedAt(System.currentTimeMillis());
            states.put(storeKey(userId, alertKey), entry);
            persistQuietly();
        }
    }

    public void ignore(long userId, String alertKey, long hours) {
        long now = System.currentTimeMillis();
        synchronized (states) {
            Entry entry = new Entry();
            entry.setStatus(STATUS_IGNORED);
            entry.setUpdatedAt(now);
            entry.setIgnoreUntil(now + Math.max(hours, 1L) * 3600L * 1000L);
            states.put(storeKey(userId, alertKey), entry);
            persistQuietly();
        }
    }

    public void restore(long userId, String alertKey) {
        synchronized (states) {
            if (states.remove(storeKey(userId, alertKey)) != null) {
                persistQuietly();
            }
        }
    }

    private String storeKey(long userId, String alertKey) {
        return userId + "|" + alertKey;
    }

    private void persistQuietly() {
        try {
            persist();
        } catch (Exception e) {
            log.warn("保存预警状态文件失败（内存状态继续生效）：{}，{}", stateFile, e.getMessage());
        }
    }

    private void persist() throws IOException {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, Entry>> it = states.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = it.next().getValue();
            if (entry == null || now - entry.getUpdatedAt() > 30L * 24 * 3600 * 1000) {
                it.remove();
            }
        }
        Path parent = stateFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = stateFile.resolveSibling(stateFile.getFileName().toString() + ".tmp");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), states);
        try {
            Files.move(tmp, stateFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, stateFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static class Entry {
        private String status;
        private long updatedAt;
        private Long ignoreUntil;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public long getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(long updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Long getIgnoreUntil() {
            return ignoreUntil;
        }

        public void setIgnoreUntil(Long ignoreUntil) {
            this.ignoreUntil = ignoreUntil;
        }

        Entry copy() {
            Entry copy = new Entry();
            copy.status = status;
            copy.updatedAt = updatedAt;
            copy.ignoreUntil = ignoreUntil;
            return copy;
        }
    }
}
