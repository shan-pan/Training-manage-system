package com.company.training.modules.course.vo;

import lombok.Data;

import java.util.List;

@Data
public class CourseQueryVO {
    private String couName;
    private List<Long> couTypeIds;
    private Long teaId;
    private Integer status; // 0草稿,1上架,2下架；学生端传 1
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    
    // 搜索相关字段
    private String keyword;
    private Long category;
    private String sortBy;
    private Integer page;
    
    // 同时兼容 page / pageNum 参数
    public void setPage(int page) {
        this.page = page;
        this.pageNum = page;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}