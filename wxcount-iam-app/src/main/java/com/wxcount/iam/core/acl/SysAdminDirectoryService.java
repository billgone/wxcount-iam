package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.SysAdminDirectoryApi;
import com.wxcount.iam.sdk.error.IamErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SysAdminDirectoryService implements SysAdminDirectoryApi {

  private final IamUserRepository userRepository;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public SysAdminDirectoryService(
      IamUserRepository userRepository, com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepository = userRepository;
    this.tenantContext = tenantContext;
  }

  @Override
  public String resolveSysAdminUserId() {
    IamUser sysAdmin =
        userRepository
            .findByTenantIdAndUsername(tenantContext.getCurrentTenantCode(), SYS_ADMIN_USERNAME)
            .filter(u -> Boolean.TRUE.equals(u.getIsBuiltin()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.USER_NOT_FOUND,
                        "sys_admin 系统恢复账号不存在（is_builtin=TRUE 且 username="
                            + SYS_ADMIN_USERNAME
                            + "；13.3 才 seed，durable 重试直至到位）"));
    if (log.isDebugEnabled()) {
      log.debug("[sys-admin] resolved sysAdminUserId={}", sysAdmin.getId());
    }
    return sysAdmin.getId();
  }
}
