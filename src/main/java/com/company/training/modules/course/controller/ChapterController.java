package com.company.training.modules.course.controller;

import com.company.training.common.web.Result;
import com.company.training.modules.course.entity.Chapter;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供课程章节管理接口
 */
@RestController
@RequestMapping("/api/chapter")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @GetMapping("/list/{courseId}")
    public Result<List<Chapter>> getChapterList(@PathVariable Long courseId) {
        return Result.success(chapterService.getChapterList(courseId));
    }

    @GetMapping("/course/{courseId}")
    public Result<Course> getCourseInfo(@PathVariable Long courseId) {
        return Result.success(chapterService.getCourseInfo(courseId));
    }

    @PostMapping
    public Result<Boolean> saveChapter(@RequestBody Chapter chapter) {
        return Result.success(chapterService.saveChapter(chapter));
    }

    @PutMapping
    public Result<Boolean> updateChapter(@RequestBody Chapter chapter) {
        return Result.success(chapterService.updateChapter(chapter));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteChapter(@PathVariable Long id) {
        return Result.success(chapterService.deleteChapter(id));
    }

    @PostMapping("/batch")
    public Result<Boolean> batchSaveChapters(@RequestBody List<Chapter> chapters) {
        return Result.success(chapterService.batchSaveChapters(chapters));
    }

    @GetMapping("/all")
    public Result<List<Chapter>> getAllChapters() {
        return Result.success(chapterService.getAllChapters());
    }

    @GetMapping("/{id}")
    public Result<Chapter> getChapterById(@PathVariable Long id) {
        return Result.success(chapterService.getChapterById(id));
    }
}
