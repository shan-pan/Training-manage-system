package com.company.training.modules.file.task;

import com.company.training.modules.file.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每天清理没有被业务表引用、且超过保留期的上传文件。
 */
@Slf4j
@Component
public class FileCleanupTask {

    @Autowired
    private FileStorageService fileStorageService;

    @Value("${file.cleanup.retention-hours:24}")
    private int retentionHours;

    @Scheduled(cron = "${file.cleanup.cron:0 30 3 * * ?}")
    public void cleanup() {
        try {
            int deleted = fileStorageService.cleanupOrphans(retentionHours);
            log.info("孤儿文件清理任务完成: retentionHours={}, deleted={}", retentionHours, deleted);
        } catch (Exception e) {
            log.error("孤儿文件清理任务失败", e);
        }
    }
}
