package com.creator.mapper;

import com.creator.entity.Tip;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface TipMapper {
    
    Tip findById(Long id);
    
    List<Tip> findByCreatorId(@Param("creatorId") Long creatorId,
                              @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByCreatorId(Long creatorId);
    
    List<Tip> findByUserId(@Param("userId") Long userId,
                           @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByUserId(Long userId);
    
    BigDecimal sumByCreatorId(Long creatorId);
    
    List<Map<String, Object>> statsByCreatorIdGroupByDate(@Param("creatorId") Long creatorId, 
                                                          @Param("days") Integer days);
    
    int insert(Tip tip);
}
