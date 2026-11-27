package com.company.training.modules.message.mapper;

import com.company.training.modules.message.entity.MessageSystem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper {

    int insert(MessageSystem message);

    List<MessageSystem> selectPageByStudent(@Param("stuId") Long stuId,
                                            @Param("type") Integer type,
                                            @Param("status") Integer status);

    List<MessageSystem> selectPageByTeacher(@Param("teaId") Long teaId,
                                            @Param("type") Integer type,
                                            @Param("status") Integer status);

    long countUnreadByStudent(@Param("stuId") Long stuId);

    long countUnreadByTeacher(@Param("teaId") Long teaId);

    int markRead(@Param("id") Long id,
                 @Param("stuId") Long stuId,
                 @Param("teaId") Long teaId);

    int markAllReadByStudent(@Param("stuId") Long stuId);

    int markAllReadByTeacher(@Param("teaId") Long teaId);

    int logicalDelete(@Param("id") Long id,
                      @Param("stuId") Long stuId,
                      @Param("teaId") Long teaId);

    List<Map<String, Object>> summaryByStudent(@Param("stuId") Long stuId);

    List<Map<String, Object>> summaryByTeacher(@Param("teaId") Long teaId);
}
