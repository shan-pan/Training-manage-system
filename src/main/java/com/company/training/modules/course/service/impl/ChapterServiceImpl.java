package com.company.training.modules.course.service.impl;

import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.course.entity.Chapter;
import com.company.training.modules.course.entity.Course;
import com.company.training.modules.course.mapper.ChapterMapper;
import com.company.training.modules.course.service.ChapterService;
import com.company.training.modules.course.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ChapterServiceImpl implements ChapterService {

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public List<Chapter> getChapterList(Long courseId) {
        return chapterMapper.selectByCourseId(courseId);
    }

    @Override
    public List<Chapter> getAllChapters() {
        return chapterMapper.selectAll();
    }

    // ChapterServiceImpl.java
    @Override
    public Course getCourseInfo(Long courseId) {
        return courseService.getCourseById(courseId); // 调用课程服务获取课程信息
    }

    @Override
    @Transactional
    public boolean saveChapter(Chapter chapter) {
        authUtil.requireTeacher();
        requireOwnCourse(chapter.getCouId());
        if (chapter.getId() == null) {
            // 新增章节
            int affected = chapterMapper.insert(chapter);
            if (affected > 0) {
                // 更新课程的章节数
                courseService.updateChapterNum(chapter.getCouId(), 1);
                log.info("新增章节: chapterId={}, courseId={}, index={}",
                        chapter.getId(), chapter.getCouId(), chapter.getChaIndex());
                return true;
            }
        } else {
            // 更新章节
            boolean success = chapterMapper.updateByPrimaryKey(chapter) > 0;
            log.info("更新章节: chapterId={}, courseId={}, index={}",
                    chapter.getId(), chapter.getCouId(), chapter.getChaIndex());
            return success;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean updateChapter(Chapter chapter) {
        authUtil.requireTeacher();
        Chapter existing = chapterMapper.selectByPrimaryKey(chapter.getId());
        if (existing == null) {
            throw new BusinessException(404, "章节不存在");
        }
        requireOwnCourse(existing.getCouId());
        if (chapter.getCouId() != null && !chapter.getCouId().equals(existing.getCouId())) {
            requireOwnCourse(chapter.getCouId());
        }
        boolean success = chapterMapper.updateByPrimaryKey(chapter) > 0;
        log.info("更新章节: chapterId={}, courseId={}, index={}",
                chapter.getId(), chapter.getCouId(), chapter.getChaIndex());
        return success;
    }


    @Override
    @Transactional
    public boolean deleteChapter(Long id) {
        authUtil.requireTeacher();
        Chapter chapter = chapterMapper.selectByPrimaryKey(id);
        if (chapter == null) {
            throw new BusinessException(404, "章节不存在");
        }
        requireOwnCourse(chapter.getCouId());
        if (chapter != null) {
            int affected = chapterMapper.deleteByPrimaryKey(id);
            if (affected > 0) {
                // 更新课程的章节数
                courseService.updateChapterNum(chapter.getCouId(), -1);
                log.info("删除章节: chapterId={}, courseId={}", id, chapter.getCouId());
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional
    public boolean batchSaveChapters(List<Chapter> chapters) {
        authUtil.requireTeacher();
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
        requireOwnCourse(courseId);

        // 先删除原有章节
        chapterMapper.deleteByCourseId(courseId);

        // 批量插入新章节
        chapters.forEach(chapter -> {
            chapter.setId(null); // 确保新增
            chapterMapper.insert(chapter);
        });

        // 更新课程章节数
        courseService.updateChapterNum(courseId, chapters.size());
        log.info("批量保存章节: courseId={}, chapterCount={}", courseId, chapters.size());
        return true;
    }

    // 在ChapterServiceImpl中实现方法
    @Override
    public Chapter getChapterById(Long id) {
        return chapterMapper.selectByPrimaryKey(id);
    }

    private void requireOwnCourse(Long couId) {
        Course course = courseService.getCourseById(couId);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        Long teacherId = authUtil.currentTeacherId();
        if (course.getTeaId() == null || !teacherId.equals(course.getTeaId())) {
            throw new BusinessException(403, "只能操作自己课程的章节");
        }
    }
}
