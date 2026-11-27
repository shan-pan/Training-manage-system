package com.company.training.modules.course.controller;

import lombok.extern.slf4j.Slf4j;
import com.company.training.modules.course.entity.Chapter;
import com.company.training.modules.course.entity.Course;
import com.company.training.common.web.Result;
import com.company.training.common.web.BusinessException;
import com.company.training.common.security.AuthUtil;
import com.company.training.modules.course.service.ChapterService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提供课程章节管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/chapter")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @Autowired
    private AuthUtil authUtil;

    @GetMapping("/list/{courseId}")
    public Result<List<Chapter>> getChapterList(@PathVariable Long courseId) {
        List<Chapter> chapters = chapterService.getChapterList(courseId);
        return Result.success(chapters);
    }

    @GetMapping("/course/{courseId}")
    public Result<Course> getCourseInfo(@PathVariable Long courseId) {
        Course course = chapterService.getCourseInfo(courseId);
        return Result.success(course);
    }

    @PostMapping
    public Result<Boolean> saveChapter(@RequestBody Chapter chapter, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        requireOwnCourse(request, chapter.getCouId());
        boolean success = chapterService.saveChapter(chapter);
        return success ? Result.success(true) : Result.error("保存失败");
    }

    @PutMapping
    public Result<Boolean> updateChapter(@RequestBody Chapter chapter, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Chapter existing = chapterService.getChapterById(chapter.getId());
        if (existing == null) {
            throw new BusinessException(404, "章节不存在");
        }
        requireOwnCourse(request, existing.getCouId());
        if (chapter.getCouId() != null && !chapter.getCouId().equals(existing.getCouId())) {
            requireOwnCourse(request, chapter.getCouId());
        }
        boolean success = chapterService.updateChapter(chapter);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteChapter(@PathVariable Long id, HttpServletRequest request) {
        authUtil.requireTeacher(request);
        Chapter existing = chapterService.getChapterById(id);
        if (existing == null) {
            throw new BusinessException(404, "章节不存在");
        }
        requireOwnCourse(request, existing.getCouId());
        boolean success = chapterService.deleteChapter(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @PostMapping("/batch")
    public Result<Boolean> batchSaveChapters(@RequestBody List<Chapter> chapters,
                                             HttpServletRequest request) {
        authUtil.requireTeacher(request);
        if (chapters == null || chapters.isEmpty()) {
            throw new BusinessException(400, "章节列表不能为空");
        }
        Long courseId = chapters.get(0).getCouId();
        if (courseId == null) {
            throw new BusinessException(400, "章节缺少课程ID");
        }
        for (Chapter chapter : chapters) {
            if (!courseId.equals(chapter.getCouId())) {
                throw new BusinessException(400, "同一批次的章节必须属于同一课程");
            }
        }
        requireOwnCourse(request, courseId);
        boolean success = chapterService.batchSaveChapters(chapters);
        return success ? Result.success(true) : Result.error("批量保存失败");
    }

    private void requireOwnCourse(HttpServletRequest request, Long couId) {
        Course course = chapterService.getCourseInfo(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId(request);
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的章节");
        }
    }

    @GetMapping("/all")
    public Result<List<Chapter>> getAllChapters() {
        List<Chapter> chapters = chapterService.getAllChapters();
        return Result.success(chapters);
    }

    @GetMapping("/{id}")
    public Result<Chapter> getChapterById(@PathVariable Long id) {
        Chapter chapter = chapterService.getChapterById(id);
        return chapter != null ? Result.success(chapter) : Result.error("章节不存在");
    }
}
