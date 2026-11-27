package com.company.training.modules.auth.mapper;

import com.company.training.modules.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户实体
     */
    User findByUsername(@Param("username") String username);
    /**
     * 重名校验：包含逻辑删除用户，与 uk_username 全表唯一索引保持一致
     * @param username 用户名
     * @return 用户数量
     */
    int countByUsername(@Param("username") String username);

    /**
     * 更新用户登录时间等信息
     * @param user 用户实体
     * @return 更新结果
     */
    int updateUserLoginInfo(User user);

    /**
     * 根据用户ID查询用户
     * @param id 用户ID
     * @return 用户实体
     */
    User findById(@Param("id") Long id);
    /**
     * 更新用户个人信息
     * @param user 用户实体
     * @return 更新结果
     */
    int updateUserProfile(User user);

    /**
     * 新增用户
     * @param newUser 新用户
     * @return 插入结果
     */
    int insert(User newUser);
    /**
     * 更新用户用户名
     * @param id 用户ID
     * @param username 新用户名
     * @return 更新结果
     */
    int updateUsername(@Param("id") Long id, @Param("username") String username);
    /**
     * 更新用户密码
     * @param id 用户ID
     * @param password 新密码
     * @return 更新结果
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    /**
     * 逻辑删除用户
     * @param id 用户ID
     * @return 更新结果
     */
    int logicalDeleteById(@Param("id") Long id);
}