package cn.ccyy.mappingwisdom.module.system.job;

import cn.ccyy.mappingwisdom.framework.quartz.core.handler.JobHandler;
import cn.ccyy.mappingwisdom.module.system.dal.dataobject.user.AdminUserDO;
import cn.ccyy.mappingwisdom.module.system.dal.mysql.user.AdminUserMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class DemoJob implements JobHandler {

    @Resource
    private AdminUserMapper adminUserMapper;

    @Override
    public String execute(String param) {
        List<AdminUserDO> users = adminUserMapper.selectList();
        return "用户数量：" + users.size();
    }

}
