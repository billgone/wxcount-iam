package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclCascadeServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock TenantContext tenantContext;

  private AclCascadeService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new AclCascadeService(aclEntryRepository, tenantContext);
  }

  @Test
  @DisplayName("softDeleteByResource：软删 resource 身份的 ACL 条目")
  void softDeleteByResource() {
    when(aclEntryRepository.softDeleteByResource(
            org.mockito.ArgumentMatchers.eq("t"),
            org.mockito.ArgumentMatchers.eq(ResourceType.KB_CATEGORY),
            org.mockito.ArgumentMatchers.eq("10"),
            org.mockito.ArgumentMatchers.any(OffsetDateTime.class)))
        .thenReturn(5);

    var result = service.softDeleteByResource(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result).isEqualTo(5);
    verify(aclEntryRepository)
        .softDeleteByResource(
            org.mockito.ArgumentMatchers.eq("t"),
            org.mockito.ArgumentMatchers.eq(ResourceType.KB_CATEGORY),
            org.mockito.ArgumentMatchers.eq("10"),
            org.mockito.ArgumentMatchers.any(OffsetDateTime.class));
  }

  @Test
  @DisplayName("restoreByResource：还原 resource 身份的 ACL 条目")
  void restoreByResource() {
    when(aclEntryRepository.restoreByResource("t", ResourceType.KB_CATEGORY, "10")).thenReturn(3);

    var result = service.restoreByResource(ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result).isEqualTo(3);
    verify(aclEntryRepository).restoreByResource("t", ResourceType.KB_CATEGORY, "10");
  }
}
