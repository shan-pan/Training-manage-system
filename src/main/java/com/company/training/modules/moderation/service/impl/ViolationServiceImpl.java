package com.company.training.modules.moderation.service.impl;

import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.moderation.dto.ViolationQueryDTO;
import com.company.training.modules.moderation.entity.ContextViolation;
import com.company.training.modules.moderation.entity.ImageViolation;
import com.company.training.modules.moderation.mapper.ViolationMapper;
import com.company.training.modules.moderation.service.ViolationService;
import com.company.training.modules.moderation.vo.ViolationHandleVO;
import com.company.training.modules.moderation.vo.ViolationSummaryVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ViolationServiceImpl implements ViolationService {

    @Autowired
    private ViolationMapper violationMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AuthUtil authUtil;

    @Override
    public PageInfo<ContextViolation> contextPage(ViolationQueryDTO query) {
        authUtil.requireTeacher();
        PageHelper.startPage(safePageNum(query), safePageSize(query));
        List<ContextViolation> list =
                violationMapper.selectContextPage(query.getRole(), query.getConclusionType());
        return new PageInfo<>(list);
    }

    @Override
    public PageInfo<ImageViolation> imagePage(ViolationQueryDTO query) {
        authUtil.requireTeacher();
        PageHelper.startPage(safePageNum(query), safePageSize(query));
        List<ImageViolation> list =
                violationMapper.selectImagePage(query.getRole(), query.getConclusionType());
        return new PageInfo<>(list);
    }

    @Override
    public ViolationSummaryVO summary() {
        authUtil.requireTeacher();
        Map<String, Object> summary = violationMapper.summary();
        ViolationSummaryVO result = new ViolationSummaryVO();
        result.setContextTotal(toLong(summary.get("contextTotal")));
        result.setContextViolation(toLong(summary.get("contextViolation")));
        result.setImageTotal(toLong(summary.get("imageTotal")));
        result.setImageViolation(toLong(summary.get("imageViolation")));
        result.setUserViolationTotal(toLong(summary.get("userViolationTotal")));
        result.setMutedUsers(toLong(summary.get("mutedUsers")));
        return result;
    }

    @Override
    @Transactional
    public ViolationHandleVO handle(String type, Long id) {
        authUtil.requireTeacher();
        Long uid;
        int affected;
        if ("context".equalsIgnoreCase(type)) {
            ContextViolation violation = violationMapper.selectContextById(id);
            if (violation == null) {
                throw new BusinessException(404, "文本违规记录不存在");
            }
            uid = violation.getUid();
            affected = violationMapper.logicalDeleteContext(id);
        } else if ("image".equalsIgnoreCase(type)) {
            ImageViolation violation = violationMapper.selectImageById(id);
            if (violation == null) {
                throw new BusinessException(404, "图片违规记录不存在");
            }
            uid = violation.getUid();
            affected = violationMapper.logicalDeleteImage(id);
        } else {
            throw new BusinessException(400, "type 只能为 context 或 image");
        }

        if (affected <= 0) {
            throw new BusinessException(404, "违规记录不存在");
        }
        violationMapper.insertUserViolation(uid);
        messageService.sendToUser(uid, 4, id, "你的内容因违规已被处理");
        log.info("处置违规内容: type={}, id={}, uid={}", type, id, uid);

        ViolationHandleVO result = new ViolationHandleVO();
        result.setHandled(true);
        result.setUid(uid);
        return result;
    }

    private int safePageNum(ViolationQueryDTO query) {
        return query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
    }

    private int safePageSize(ViolationQueryDTO query) {
        return query.getPageSize() == null || query.getPageSize() < 1 ? 20 : query.getPageSize();
    }

    private Long toLong(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}
