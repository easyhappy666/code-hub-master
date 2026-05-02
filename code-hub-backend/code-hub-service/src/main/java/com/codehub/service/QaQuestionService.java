package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.QaQuestion;

import java.util.List;
import java.util.Map;

/**
 * 问答问题 Service 接口
 */
public interface QaQuestionService extends IService<QaQuestion> {

    /** 获取问题列表（分页） */
    Map<String, Object> getQuestionList(Integer page, Integer size, Long categoryId, String tag, Integer status, String keyword, String sort);

    /** 获取问题详情 */
    Map<String, Object> getQuestionDetail(Long id);

    /** 创建问题 */
    QaQuestion createQuestion(QaQuestion question, Long userId);

    /** 更新问题 */
    QaQuestion updateQuestion(QaQuestion question, Long userId);

    /** 删除问题 */
    void deleteQuestion(Long id, Long userId);

    /** 增加浏览数 */
    void incrementViews(Long id);

    /** 获取用户问题列表 */
    List<QaQuestion> getUserQuestions(Long userId, Integer page, Integer size);

    /** 关闭问题 */
    void closeQuestion(Long id, Long userId);

    /** 点赞/取消点赞问题 */
    Map<String, Object> likeQuestion(Long questionId, Long userId);

    /** 检查用户是否点赞了问题 */
    boolean checkQuestionLikeStatus(Long questionId, Long userId);
}
