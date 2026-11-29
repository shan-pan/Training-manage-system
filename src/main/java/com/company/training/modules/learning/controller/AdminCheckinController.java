package com.company.training.modules.learning.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.learning.service.CheckinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运维接口：按 student_clock 重建 Redis Bitmap。
 * 权限：教师 token / 管理员白名单。
 */
@RestController
@RequestMapping("/api/admin/checkin")
public class AdminCheckinController {

    @Autowired
    private CheckinService checkinService;

    @PostMapping("/rebuild")
    public Result<Integer> rebuild(@RequestParam(required = false) String month) {
        return Result.success(checkinService.rebuildForCurrentTeacher(month));
    }
}
