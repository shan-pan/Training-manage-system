package com.company.training.modules.practice.mapper;

import com.company.training.modules.practice.entity.Practice;
import com.company.training.modules.practice.vo.PracticeVO;
import java.util.List;

public interface PracticeMapper {
    int deleteByPrimaryKey(Long id);

    int insert(Practice record);

    Practice selectByPrimaryKey(Long id);

    int updateByPrimaryKey(Practice record);

    List<Practice> selectByCourseId(Long courseId);

    int deleteByCourseId(Long courseId);

    List<Practice> selectAll();

    List<PracticeVO> selectAllVO();

    List<Practice> selectByTeacherId(Long teacherId);

    List<PracticeVO> selectVOByTeacherId(Long teacherId);
}