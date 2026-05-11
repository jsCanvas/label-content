package com.creator.service;

import com.creator.common.PageResult;
import com.creator.entity.Comment;
import com.creator.mapper.CommentMapper;
import com.creator.mapper.LikeMapper;
import com.creator.mapper.WorkMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private static final Logger logger = LoggerFactory.getLogger(CommentService.class);
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private WorkMapper workMapper;
    
    @Autowired
    private LikeMapper likeMapper;
    
    public Comment findById(Long id) {
        return commentMapper.findById(id);
    }
    
    public PageResult<Comment> findByWorkId(Long workId, Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        List<Comment> comments = commentMapper.findByWorkId(workId, offset, size);
        
        // 加载回复和点赞状态
        for (Comment comment : comments) {
            comment.setReplies(commentMapper.findReplies(comment.getId()));
            if (userId != null) {
                comment.setIsLiked(likeMapper.findByUserAndTarget(userId, comment.getId(), 2) != null);
                for (Comment reply : comment.getReplies()) {
                    reply.setIsLiked(likeMapper.findByUserAndTarget(userId, reply.getId(), 2) != null);
                }
            }
        }
        
        return PageResult.of(comments, commentMapper.countByWorkId(workId), page, size);
    }
    
    @Transactional
    public Comment create(Comment comment) {
        comment.setLikeCount(0);
        comment.setStatus(1);
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        commentMapper.insert(comment);
        workMapper.incrementCommentCount(comment.getWorkId(), 1);
        logger.info("comment created userId={} workId={} commentId={} parentId={}",
                comment.getUserId(), comment.getWorkId(), comment.getId(), comment.getParentId());
        return commentMapper.findById(comment.getId());
    }
    
    @Transactional
    public void delete(Long id) {
        Comment comment = commentMapper.findById(id);
        if (comment != null) {
            commentMapper.updateStatus(id, 0);
            workMapper.incrementCommentCount(comment.getWorkId(), -1);
            logger.info("comment deleted userId={} workId={} commentId={}",
                    comment.getUserId(), comment.getWorkId(), comment.getId());
        }
    }
}
