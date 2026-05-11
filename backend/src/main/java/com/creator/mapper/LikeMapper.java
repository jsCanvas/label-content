package com.creator.mapper;

import com.creator.entity.Like;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {
    
    Like findByUserAndTarget(@Param("userId") Long userId, @Param("targetId") Long targetId, 
                             @Param("targetType") Integer targetType);
    
    int insert(Like like);
    
    int delete(@Param("userId") Long userId, @Param("targetId") Long targetId, 
               @Param("targetType") Integer targetType);
}
