package com.company.training.modules.interaction.service;

import com.company.training.modules.interaction.vo.CourseCollectionVO;

import java.util.List;

/**
 * 学生课程收藏。
 */
public interface StudentCourseCollectionService {

    /** 当前学生添加收藏，返回提示语 */
    String addCollection(Long couId);

    /** 当前学生取消收藏，返回提示语 */
    String removeCollection(Long couId);

    /** 学生收藏列表（本人或教师） */
    List<CourseCollectionVO> getCollections(Long stuId);

    /** 当前学生是否已收藏某课程 */
    boolean checkForCurrentStudent(Long couId);

    /** 指定学生是否已收藏某课程（内部使用） */
    boolean checkCollectionStatus(Long stuId, Long couId);

    /** 课程收藏数量 */
    int getCollectionCountByCouId(Long couId);
}
