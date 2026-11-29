package com.company.training.modules.community.service.impl;
import lombok.extern.slf4j.Slf4j;
import com.company.training.common.util.AuthUtil;
import com.company.training.common.web.BusinessException;
import com.company.training.modules.community.dto.QuestionImagesDTO;
import com.company.training.modules.community.entity.TopicQuestion;
import com.company.training.modules.community.entity.TopicQuestionCollection;
import com.company.training.modules.community.entity.TopicQuestionLike;
import com.company.training.modules.community.vo.TopicQuestionVO;
import com.company.training.modules.community.mapper.TopicQuestionMapper;
import com.company.training.modules.community.mapper.TopicQuestionCollectionMapper;
import com.company.training.modules.community.mapper.TopicQuestionLikeMapper;
import com.company.training.modules.file.service.FileStorageService;
import com.company.training.modules.message.service.MessageService;
import com.company.training.modules.community.service.TopicQuestionService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class TopicQuestionServiceImpl implements TopicQuestionService {
    
    @Autowired
    private TopicQuestionMapper topicQuestionMapper;
    
    @Autowired
    private TopicQuestionLikeMapper topicQuestionLikeMapper;
    
    @Autowired
    private TopicQuestionCollectionMapper topicQuestionCollectionMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AuthUtil authUtil;

    @Value("${file.upload-dir:uploads/img}")
    private String uploadDir;
    
    @Override
    public List<TopicQuestion> getTopicQuestionList() {
        return topicQuestionMapper.selectAll();
    }
    
    @Override
    public List<TopicQuestion> getTopicQuestionList(Integer pageNum, Integer pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        return topicQuestionMapper.selectWithPagination(offset, pageSize);
    }
    
    @Override
    public PageInfo<TopicQuestionVO> getTopicQuestionPage(Integer pageNum, Integer pageSize) {
        int page = pageNum != null && pageNum > 0 ? pageNum : 1;
        int size = pageSize != null && pageSize > 0 ? pageSize : 10;
        PageHelper.startPage(page, size);
        return new PageInfo<>(topicQuestionMapper.selectAllVO());
    }

    @Override
    public TopicQuestion getTopicQuestionById(Long id) {
        TopicQuestion question = topicQuestionMapper.selectByPrimaryKey(id);
        if (question == null) {
            throw new BusinessException(404, "问题不存在");
        }
        return question;
    }
    
    @Override
    public List<TopicQuestion> getTopicQuestionByStudentId(Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        return topicQuestionMapper.selectByStudentId(stuId);
    }
    
    @Override
    public List<TopicQuestion> getTopicQuestionByClassId(Long classId) {
        return topicQuestionMapper.selectByClassId(classId);
    }
    
    @Override
    @Transactional
    public void createTopicQuestion(TopicQuestion topicQuestion) {
        authUtil.requireStudent();
        Long stuId = authUtil.currentStudentId();
        if (topicQuestion.getStuId() == null) {
            topicQuestion.setStuId(stuId);
        } else if (!stuId.equals(topicQuestion.getStuId())) {
            throw new BusinessException(403, "只能发布自己的问题");
        }
        topicQuestion.setCreateTime(new Date());
        topicQuestion.setUpdateTime(new Date());
        topicQuestion.setDeleted(0);
        topicQuestion.setLikeNum(0);
        topicQuestion.setCollectionNum(0);
        topicQuestion.setHasAdopt(0);
        topicQuestionMapper.insert(topicQuestion);
        log.info("创建话题: id={}, stuId={}, classId={}",
                topicQuestion.getId(), topicQuestion.getStuId(), topicQuestion.getClassId());
    }
    
    @Override
    @Transactional
    public void updateTopicQuestion(TopicQuestion topicQuestion) {
        requireQuestionOwner(topicQuestion.getId());
        topicQuestion.setUpdateTime(new Date());
        topicQuestionMapper.updateByPrimaryKey(topicQuestion);
        log.info("更新话题: id={}", topicQuestion.getId());
    }

    @Override
    @Transactional
    public void deleteTopicQuestion(Long id) {
        requireQuestionOwner(id);
        TopicQuestion topicQuestion = new TopicQuestion();
        topicQuestion.setId(id);
        topicQuestion.setDeleted(1);
        topicQuestion.setUpdateTime(new Date());
        topicQuestionMapper.updateByPrimaryKey(topicQuestion);
        log.info("删除话题: id={}", id);
    }

    @Override
    @Transactional
    public void likeTopicQuestion(Long id, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        // 检查是否已经点赞
        TopicQuestionLike existingLike = topicQuestionLikeMapper.selectByStuIdAndQId(stuId, id);
        
        if (existingLike == null) {
            // 新增点赞记录
            TopicQuestionLike like = new TopicQuestionLike();
            like.setStuId(stuId);
            like.setQId(id);
            like.setLike(1);
            like.setCreateTime(new Date());
            like.setUpdateTime(new Date());
            topicQuestionLikeMapper.insert(like);
            
            // 更新问题点赞数
            topicQuestionMapper.incrementLikeNum(id);
        } else {
            // 切换点赞状态
            int newLikeStatus = existingLike.getLike() == 1 ? 0 : 1;
            existingLike.setLike(newLikeStatus);
            existingLike.setUpdateTime(new Date());
            topicQuestionLikeMapper.updateByPrimaryKey(existingLike);
            
            // 更新问题点赞数
            if (newLikeStatus == 1) {
                topicQuestionMapper.incrementLikeNum(id);
            } else {
                topicQuestionMapper.decrementLikeNum(id);
            }
        }
    }
    
    @Override
    @Transactional
    public void collectTopicQuestion(Long id, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        // 检查是否已经收藏
        TopicQuestionCollection existingCollection = topicQuestionCollectionMapper.selectByStuIdAndQId(stuId, id);
        
        if (existingCollection == null) {
            // 新增收藏记录
            TopicQuestionCollection collection = new TopicQuestionCollection();
            collection.setStuId(stuId);
            collection.setQId(id);
            collection.setCollection(1);
            collection.setCreateTime(new Date());
            collection.setUpdateTime(new Date());
            topicQuestionCollectionMapper.insert(collection);
            
            // 更新问题收藏数
            topicQuestionMapper.incrementCollectionNum(id);
        } else {
            // 切换收藏状态
            int newCollectionStatus = existingCollection.getCollection() == 1 ? 0 : 1;
            existingCollection.setCollection(newCollectionStatus);
            existingCollection.setUpdateTime(new Date());
            topicQuestionCollectionMapper.updateByPrimaryKey(existingCollection);
            
            // 更新问题收藏数
            if (newCollectionStatus == 1) {
                topicQuestionMapper.incrementCollectionNum(id);
            } else {
                topicQuestionMapper.decrementCollectionNum(id);
            }
        }
    }
    
    @Override
    public List<String> getQuestionTypes() {
        return topicQuestionMapper.selectDistinctQuestionTypes();
    }
    

    
    @Override
    public List<String> getQuestionImages(Long qId) {
        return topicQuestionMapper.selectImagesByQuestionId(qId);
    }

    @Override
    @Transactional
    public void addQuestionImages(Long qId, List<String> urls) {
        requireQuestionOwner(qId);
        if (urls == null || urls.isEmpty()) {
            return;
        }
        for (String url : urls) {
            if (url != null && !url.isBlank()) {
                topicQuestionMapper.insertImage(qId, url.trim());
            }
        }
    }

    @Override
    @Transactional
    public void deleteQuestionImage(Long imageId) {
        Long qId = getQuestionIdByImageId(imageId);
        if (qId == null) {
            throw new BusinessException(404, "图片不存在");
        }
        requireQuestionOwner(qId);
        String url = topicQuestionMapper.selectImageUrlById(imageId);
        topicQuestionMapper.logicalDeleteImage(imageId);
        if (url != null && !url.isBlank()) {
            fileStorageService.deleteByUrlQuietly(url);
            log.info("删除话题图片: imageId={}, url={}", imageId, url);
        }
    }

    @Override
    public Long getQuestionIdByImageId(Long imageId) {
        return topicQuestionMapper.selectQuestionIdByImageId(imageId);
    }
    
    @Override
    @Transactional
    public void adoptQuestion(Long id) {
        authUtil.requireTeacher();
        TopicQuestion question = topicQuestionMapper.selectByPrimaryKey(id);
        if (question != null) {
            boolean firstAdopt = question.getHasAdopt() == null || question.getHasAdopt() != 1;
            question.setHasAdopt(1);
            question.setUpdateTime(new Date());
            topicQuestionMapper.updateByPrimaryKey(question);
            if (firstAdopt) {
                messageService.sendToStudent(question.getStuId(), 3, id, "你的问题已被采纳");
            }
            log.info("采纳话题: id={}, stuId={}", id, question.getStuId());
        }
    }
    
    @Override
    @Transactional
    public void cancelAdoptQuestion(Long id) {
        authUtil.requireTeacher();
        TopicQuestion question = topicQuestionMapper.selectByPrimaryKey(id);
        if (question != null) {
            question.setHasAdopt(0);
            question.setUpdateTime(new Date());
            topicQuestionMapper.updateByPrimaryKey(question);
            log.info("取消采纳话题: id={}", id);
        }
    }
    
    @Override
    @Transactional
    public void batchAdoptQuestions(List<Long> ids) {
        authUtil.requireTeacher();
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请提供要采纳的问题ID列表");
        }
        for (Long id : ids) {
            adoptQuestion(id);
        }
        log.info("批量采纳话题: count={}, ids={}", ids.size(), ids);
    }
    
    @Override
    @Transactional
    public void rejectQuestion(Long id) {
        authUtil.requireTeacher();
        TopicQuestion question = topicQuestionMapper.selectByPrimaryKey(id);
        if (question != null) {
            boolean firstReject = question.getHasAdopt() == null || question.getHasAdopt() != 2;
            question.setHasAdopt(2);
            question.setUpdateTime(new Date());
            topicQuestionMapper.updateByPrimaryKey(question);
            if (firstReject) {
                log.info("驳回话题: id={}, stuId={}", id, question.getStuId());
                messageService.sendToStudent(question.getStuId(), 3, id, "你的问题已被驳回");
            }
        }
    }

    @Override
    public boolean getCollectStatus(Long qId, Long stuId) {
        authUtil.requireSelfOrTeacher(stuId);
        TopicQuestionCollection collection = topicQuestionCollectionMapper.selectByStuIdAndQId(stuId, qId);
        return collection != null && collection.getCollection() != null && collection.getCollection() == 1;
    }

    @Override
    public PageInfo<TopicQuestion> getMyCollectedQuestionsPage(Integer pageNum, Integer pageSize) {
        Long stuId = authUtil.currentStudentId();
        int page = pageNum != null && pageNum > 0 ? pageNum : 1;
        int size = pageSize != null && pageSize > 0 ? pageSize : 10;
        PageHelper.startPage(page, size);
        return new PageInfo<>(topicQuestionCollectionMapper.selectCollectedQuestions(stuId));
    }

    @Override
    public List<String> addQuestionImagesForCurrentUser(Long qId, QuestionImagesDTO dto) {
        requireQuestionOwner(qId);
        List<String> urls = new java.util.ArrayList<>();
        if (dto.getUrls() != null) {
            for (Object item : dto.getUrls()) {
                if (item != null) {
                    urls.add(item.toString());
                }
            }
        }
        if (dto.getUrl() != null && !dto.getUrl().isBlank()) {
            urls.add(dto.getUrl());
        }
        if (urls.isEmpty()) {
            throw new BusinessException("请提供图片 URL");
        }
        addQuestionImages(qId, urls);
        return getQuestionImages(qId);
    }

    private void requireQuestionOwner(Long questionId) {
        authUtil.requireStudent();
        TopicQuestion question = topicQuestionMapper.selectByPrimaryKey(questionId);
        if (question == null) {
            throw new BusinessException(404, "问题不存在");
        }
        Long stuId = authUtil.currentStudentId();
        if (question.getStuId() == null || !stuId.equals(question.getStuId())) {
            throw new BusinessException(403, "只能操作自己的问题");
        }
    }
}
