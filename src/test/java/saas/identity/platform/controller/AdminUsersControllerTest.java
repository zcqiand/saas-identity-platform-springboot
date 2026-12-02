package saas.identity.platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import saas.identity.platform.entity.Generated.SysUser;
import saas.identity.platform.repository.SysUserRepository;
import saas.identity.shared.dto.AdminUsersListSysUsers200Response;
import saas.identity.shared.dto.SysUserStatus;

/**
 * M01.F05.I01 平台级用户模糊搜索（批 18，2026-11-05 人裁「搜索选人」；REQ-2026-038 契约补登消费侧 2026-12-02 落地本仓——nextjs
 * 参照实现同语义）。
 *
 * <p>语义：query contains 大小写不敏感匹配 username/email，缺省列全量；家族排序约定 created_at DESC + id ASC
 * tiebreak（TenantMembersControllerSortTest 同款）；契约 SysUser 无 password 字段。
 */
class AdminUsersControllerTest {

  @Test
  void list_sortsCreatedAtDesc_withDeterministicIdTiebreak() {
    SysUserRepository users = mock(SysUserRepository.class);
    when(users.findAll(any(Pageable.class)))
        .thenReturn(org.springframework.data.domain.Page.empty());
    AdminUsersController ctrl = new AdminUsersController(users);

    ctrl.adminUsersListSysUsers(null, null, null);

    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    verify(users).findAll(pageable.capture());
    Sort sort = pageable.getValue().getSort();
    Sort.Order createdAt = sort.getOrderFor("createdAt");
    assertNotNull(createdAt, "list 必须显式按 createdAt 排序");
    assertEquals(Sort.Direction.DESC, createdAt.getDirection(), "家族约定：created_at DESC");
    Sort.Order id = sort.getOrderFor("id");
    assertNotNull(id, "同 created_at 必须有确定性 tiebreak（id）");
    assertEquals(Sort.Direction.ASC, id.getDirection(), "tiebreak 方向 = id ASC");
  }

  @Test
  void list_blankQuery_fallsBackToFindAll() {
    SysUserRepository users = mock(SysUserRepository.class);
    when(users.findAll(any(Pageable.class)))
        .thenReturn(org.springframework.data.domain.Page.empty());
    AdminUsersController ctrl = new AdminUsersController(users);

    ctrl.adminUsersListSysUsers("  ", null, null);

    verify(users).findAll(any(Pageable.class));
    verify(users, never())
        .findByUsernameIgnoreCaseContainingOrEmailIgnoreCaseContaining(any(), any(), any());
  }

  @Test
  void list_queryHit_mapsViewWithoutPasswordLeak() {
    SysUserRepository users = mock(SysUserRepository.class);
    SysUser u = new SysUser();
    u.setId(UUID.fromString("22222222-2222-2222-2222-222222222222"));
    u.setUsername("ct-search");
    u.setEmail("ct-search@contract-test.io");
    u.setStatus((short) 1);
    when(users.findByUsernameIgnoreCaseContainingOrEmailIgnoreCaseContaining(
            any(), any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(u)));
    AdminUsersController ctrl = new AdminUsersController(users);

    AdminUsersListSysUsers200Response resp =
        ctrl.adminUsersListSysUsers("ct-search", 0, 20).getBody();

    assertNotNull(resp);
    assertEquals(1, resp.getItems().size());
    assertEquals("ct-search", resp.getItems().get(0).getUsername());
    assertEquals(SysUserStatus.ACTIVE, resp.getItems().get(0).getStatus());
    assertEquals(0, resp.getPage());
    assertEquals(20, resp.getPageSize());
    // 契约 SysUser 无 password 字段——凭据不外泄（DTO 类型层面就没有该字段，编译期保证）
  }
}
