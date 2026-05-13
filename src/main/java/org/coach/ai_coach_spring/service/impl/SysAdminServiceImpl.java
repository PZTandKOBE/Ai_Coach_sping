package org.coach.ai_coach_spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.coach.ai_coach_spring.mapper.SysAdminMapper;
import org.coach.ai_coach_spring.model.dto.AdminLoginReq;
import org.coach.ai_coach_spring.model.entity.SysAdmin;
import org.coach.ai_coach_spring.security.utils.JwtUtils;
import org.coach.ai_coach_spring.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SysAdminServiceImpl implements SysAdminService {

    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public String login(AdminLoginReq req) {
        LambdaQueryWrapper<SysAdmin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysAdmin::getUsername, req.getUsername());
        SysAdmin admin = sysAdminMapper.selectOne(queryWrapper);

        if (admin == null) {
            throw new RuntimeException("账号不存在");
        }
        if (admin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 校验 BCrypt 密码
        if (!passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 签发 Token
        return jwtUtils.generateToken(admin.getUsername());
    }
}