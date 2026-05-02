package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.QaAnswer;

import java.util.List;
import java.util.Map;

/**
 * 问答回答 Service 接口
 */
public interface QaAnswerService extends IService<QaAnswer> {

    /** 获取问题的回答列表 */
    List<Map<String, Object>> getAnswersByQuestion(Long questionId, Long currentUserId);

    /** 创建回答 */
    QaAnswer createAnswer(QaAnswer answer, Long userId);

    /** 更新回答 */
    QaAnswer updateAnswer(QaAnswer answer, Long userId);

    /** 删除回答 */
    void deleteAnswer(Long id, Long userId);

    /** 采纳最佳答案 */
    void acceptBestAnswer(Long questionId, Long answerId, Long userId);

    /** 点赞回答 */
    void likeAnswer(Long answerId, Long userId);

    /** 取消点赞 */
    void unlikeAnswer(Long answerId, Long userId);
}
