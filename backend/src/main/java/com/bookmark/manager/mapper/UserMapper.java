package com.bookmark.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmark.manager.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    User selectByUsername(String username);
    
    @Select("SELECT COUNT(*) > 0 FROM sys_user WHERE username = #{username}")
    boolean existsByUsername(String username);
    
    @Select("SELECT * FROM sys_user WHERE role = #{role}")
    List<User> selectByRole(String role);
}
