package com.dstar.smartparking.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dstar.smartparking.entity.SysRole;
import com.dstar.smartparking.mapper.SysRoleMapper;
import com.dstar.smartparking.service.RoleService;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements RoleService {
}