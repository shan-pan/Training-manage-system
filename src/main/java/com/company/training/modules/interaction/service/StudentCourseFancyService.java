package com.company.training.modules.interaction.service;

import com.company.training.modules.interaction.vo.CourseFancyVO;

import java.util.List;

/**
 * 学生课程点赞。
 */
public interface StudentCourseFancyService {

    /** 当前学生添加点赞，返回提示语 */
    String addFancy(Long couId);

    /** 当前学生取消点赞，返回提示语 */
    String removeFancy(Long couId);

    /** 学生点赞列表（本人或教师） */
    List<CourseFancyVO> getFancies(Long stuId);

    /** 当前学生是否已点赞某课程 */
    boolean checkForCurrentStudent(Long couId);

    /** 指定学生是否已点赞某课程（内部使用） */
    boolean checkFancyStatus(Long stuId, Long couId);

    /** 课程点赞数量 */
    int getFancyCountByCouId(Long couId);
}
