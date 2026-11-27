package com.company.training.modules.file.mapper;

import com.company.training.modules.file.entity.SysFile;
import org.apache.ibatis.annotations.Param;

public interface SysFileMapper {

    int insert(SysFile file);

    SysFile selectByStoredName(@Param("storedName") String storedName);

    SysFile selectByUrl(@Param("url") String url);

    /** 统计业务表中对该 URL 的引用数（只统计未删除数据）。 */
    int countReferences(@Param("url") String url);

    int markDeleted(@Param("id") Long id);
}
