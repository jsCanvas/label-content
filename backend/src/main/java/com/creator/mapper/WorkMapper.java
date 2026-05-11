package com.creator.mapper;

import com.creator.entity.Work;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface WorkMapper {
    
    Work findById(Long id);
    
    List<Work> findAll(@Param("keyword") String keyword, @Param("creatorId") Long creatorId,
                       @Param("isPaid") Integer isPaid, @Param("status") Integer status,
                       @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countAll(@Param("keyword") String keyword, @Param("creatorId") Long creatorId,
                  @Param("isPaid") Integer isPaid, @Param("status") Integer status);
    
    List<Work> findByCreatorId(@Param("creatorId") Long creatorId, 
                               @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    List<Work> findPopular(@Param("limit") Integer limit);
    
    List<Work> findLatest(@Param("limit") Integer limit);
    
    int insert(Work work);
    
    int update(Work work);
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    int incrementViewCount(Long id);
    
    int incrementLikeCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    int incrementCommentCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    int delete(Long id);
}
