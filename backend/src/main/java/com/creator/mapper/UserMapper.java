package com.creator.mapper;

import com.creator.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    
    User findById(Long id);
    
    User findByUsername(String username);
    
    List<User> findAll(@Param("keyword") String keyword, @Param("role") Integer role, 
                       @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    Long countAll(@Param("keyword") String keyword, @Param("role") Integer role);
    
    int insert(User user);
    
    int update(User user);
    
    int updateBalance(@Param("id") Long id, @Param("amount") java.math.BigDecimal amount);
    
    int delete(Long id);
}
