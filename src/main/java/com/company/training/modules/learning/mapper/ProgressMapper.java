package com.company.training.modules.learning.mapper;

import com.company.training.modules.learning.dto.ProgressUpdateDTO;
import com.company.training.modules.learning.vo.ChapterProgressVO;
import com.company.training.modules.learning.vo.CourseProgressVO;
import com.company.training.modules.learning.vo.StudentProgressVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProgressMapper {

    int upsertProgress(ProgressUpdateDTO dto);

    int countChapterInCourse(@Param("couId") Long couId, @Param("chapterId") Long chapterId);

    /** 条件更新：只有从未发过且已完成时才返回 1，保证章节积分只发一次 */
    int markScoreAwarded(@Param("stuId") Long stuId,
                         @Param("couId") Long couId,
                         @Param("chapterId") Long chapterId);

    List<CourseProgressVO> selectCourseProgressByStuId(@Param("stuId") Long stuId);

    List<StudentProgressVO> selectStudentProgressByCourseId(@Param("couId") Long couId,
                                                            @Param("classId") Long classId);

    List<ChapterProgressVO> selectChapterProgress(@Param("stuId") Long stuId,
                                                  @Param("couId") Long couId);
}
