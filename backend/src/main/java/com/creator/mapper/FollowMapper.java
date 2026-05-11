package com.creator.mapper;

import com.creator.entity.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FollowMapper {
    
    Follow findByUserAndCreator(@Param("userId") Long userId, @Param("creatorId") Long creatorId);
    
    List<Follow> findByUserId(@Param("userId") Long userId,
                              @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByUserId(Long userId);
    
    List<Follow> findByCreatorId(@Param("creatorId") Long creatorId,
                                 @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByCreatorId(Long creatorId);
    
    int insert(Follow follow);
    
    int delete(@Param("userId") Long userId, @Param("creatorId") Long creatorId);
}
