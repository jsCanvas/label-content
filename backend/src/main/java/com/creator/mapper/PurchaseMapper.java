package com.creator.mapper;

import com.creator.entity.Purchase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PurchaseMapper {
    
    Purchase findById(Long id);
    
    Purchase findByUserAndWork(@Param("userId") Long userId, @Param("workId") Long workId);
    
    List<Purchase> findByUserId(@Param("userId") Long userId,
                                @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByUserId(Long userId);
    
    List<Purchase> findByWorkId(@Param("workId") Long workId,
                                @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countByWorkId(Long workId);
    
    BigDecimal sumByCreatorId(Long creatorId);
    
    List<Map<String, Object>> statsByCreatorIdGroupByDate(@Param("creatorId") Long creatorId, 
                                                          @Param("days") Integer days);
    
    int insert(Purchase purchase);
}
