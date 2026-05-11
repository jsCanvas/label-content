package com.creator.mapper;

import com.creator.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {
    
    Comment findById(Long id);
    
    List<Comment> findByWorkId(@Param("workId") Long workId,
                               @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByWorkId(Long workId);
    
    List<Comment> findReplies(@Param("parentId") Long parentId);
    
    int insert(Comment comment);
    
    int update(Comment comment);
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    int incrementLikeCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    int delete(Long id);
}
