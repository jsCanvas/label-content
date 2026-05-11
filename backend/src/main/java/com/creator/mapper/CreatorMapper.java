package com.creator.mapper;

import com.creator.entity.Creator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CreatorMapper {
    
    Creator findById(Long id);
    
    Creator findByUserId(Long userId);
    
    List<Creator> findAll(@Param("keyword") String keyword, @Param("status") Integer status,
                          @Param("category") String category,
                          @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countAll(@Param("keyword") String keyword, @Param("status") Integer status,
                  @Param("category") String category);
    
    List<Creator> findPopular(@Param("limit") Integer limit);
    
    int insert(Creator creator);
    
    int update(Creator creator);
    
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, 
                     @Param("rejectReason") String rejectReason);
    
    int incrementFansCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    int incrementWorksCount(@Param("id") Long id, @Param("delta") Integer delta);
    
    int incrementIncome(@Param("id") Long id, @Param("amount") BigDecimal amount);
    
    int delete(Long id);
}
