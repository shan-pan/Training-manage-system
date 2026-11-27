package com.company.training.modules.course.service;

import com.company.training.modules.course.entity.Chapter;
import com.company.training.modules.course.entity.Course;
import java.util.List;

public interface ChapterService {
    List<Chapter> getChapterList(Long courseId);

    boolean saveChapter(Chapter chapter);

    boolean updateChapter(Chapter chapter);

    boolean deleteChapter(Long id);

    boolean batchSaveChapters(List<Chapter> chapters);

    Course getCourseInfo(Long courseId);

    // 在ChapterService中添加方法
    Chapter getChapterById(Long id);

    List<Chapter> getAllChapters();

}
