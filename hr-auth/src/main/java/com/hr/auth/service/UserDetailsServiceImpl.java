package com.hr.auth.service;

import com.hr.auth.entity.SysPermission;
import com.hr.auth.entity.SysRole;
import com.hr.auth.entity.SysUser;
import com.hr.auth.mapper.SysPermissionMapper;
import com.hr.auth.mapper.SysRoleMapper;
import com.hr.auth.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security UserDetailsService 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser sysUser = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return buildUserDetails(sysUser);
    }

    public UserDetails loadUserByUserId(Long userId) {
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在: " + userId);
        }
        return buildUserDetails(sysUser);
    }

    private UserDetails buildUserDetails(SysUser sysUser) {
        List<SysRole> roles = sysRoleMapper.selectByUserId(sysUser.getId());
        List<SysPermission> permissions = sysPermissionMapper.selectByUserId(sysUser.getId());

        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getRoleCode()))
                .collect(Collectors.toList());

        authorities.addAll(permissions.stream()
                .map(p -> new SimpleGrantedAuthority(p.getPermCode()))
                .toList());

        return User.builder()
                .username(sysUser.getUsername())
                .password(sysUser.getPassword())
                .authorities(authorities)
                .accountLocked(sysUser.getStatus() != null && sysUser.getStatus() == 0)
                .disabled(sysUser.getStatus() != null && sysUser.getStatus() == 2)
                .build();
    }
}