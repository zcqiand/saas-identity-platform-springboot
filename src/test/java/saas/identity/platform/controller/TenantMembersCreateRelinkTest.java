package saas.identity.platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import saas.identity.platform.entity.Generated.SysUser;
import saas.identity.platform.entity.Generated.TenantMember;
import saas.identity.platform.repository.SysRoleRepository;
import saas.identity.platform.repository.SysUserRepository;
import saas.identity.platform.repository.TenantMemberRepository;
import saas.identity.platform.repository.TenantMemberRoleRepository;
import saas.identity.platform.security.TenantGuard;
import saas.identity.shared.dto.CreateSysUserRequest;
import saas.identity.shared.dto.TenantMemberUserView;

/**
 * M00.F02.I02 创建成员——批 16「重建即复用」语义（2026-11-05 人工测试反馈 + 人裁；nextjs 参照实现同语义， 2026-12-02 同步本仓）。
 *
 * <p>背景：sys_user 全局唯一（uk_sys_user_username/email），DELETE 成员只摘 tenant_member 不删 sys_user
 * （跨租户共享设计）——重加同名用户原实现无条件 INSERT 撞唯一约束 → 500。语义：①username/email 命中既有 sys_user 时不插新行，直接建
 * tenant_member 挂上去（body.password 忽略，user id 保留）→ 201；②同租户已是 成员 → 409
 * ALREADY_MEMBER；③username/email 分属不同用户 → 409 USER_CONFLICT；④无命中且无 password → 400
 * BAD_REQUEST（创建新用户仍必填）。
 */
class TenantMembersCreateRelinkTest {

  private static final String TENANT = "11111111-1111-1111-1111-111111111111";
  private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

  private TenantMembersController ctrl(
      TenantMemberRepository members,
      SysUserRepository users,
      TenantMemberRoleRepository memberRoles,
      SysRoleRepository sysRoles) {
    return new TenantMembersController(
        members,
        memberRoles,
        users,
        sysRoles,
        mock(TenantGuard.class),
        new MemberViewAssembler(memberRoles, sysRoles));
  }

  private CreateSysUserRequest body(String username, String email, String password) {
    CreateSysUserRequest b = new CreateSysUserRequest();
    b.setUsername(username);
    b.setEmail(email);
    b.setPassword(password);
    return b;
  }

  @Test
  void relink_reusesExistingUser_ignoresPassword_returns201() {
    TenantMemberRepository members = mock(TenantMemberRepository.class);
    TenantMemberRoleRepository memberRoles = mock(TenantMemberRoleRepository.class);
    SysUserRepository users = mock(SysUserRepository.class);
    SysRoleRepository sysRoles = mock(SysRoleRepository.class);
    SysUser existing = new SysUser();
    existing.setId(USER_ID);
    existing.setUsername("bob");
    existing.setEmail("bob@contract-test.io");
    existing.setStatus((short) 1);
    when(users.findTop2ByUsernameOrEmail("bob", "bob@contract-test.io"))
        .thenReturn(List.of(existing));
    when(members.findByTenantIdAndUserId(any(UUID.class), any(UUID.class)))
        .thenReturn(Optional.empty());
    when(memberRoles.findByMemberId(any(UUID.class))).thenReturn(List.of());
    when(members.save(any(TenantMember.class))).thenAnswer(inv -> inv.getArgument(0));
    TenantMembersController c = ctrl(members, users, memberRoles, sysRoles);

    // password 传了新值也必须被忽略（user id 与原口令保留）
    ResponseEntity<TenantMemberUserView> resp =
        c.tenantMembersCreateTenantUser(
            TENANT, body("bob", "bob@contract-test.io", "new-password-456"));

    assertEquals(HttpStatus.CREATED, resp.getStatusCode(), "复用路径必须 201（家族 CT 严格断言）");
    assertEquals(USER_ID, resp.getBody().getId(), "user id 不变（复用不重建）");
    verify(users, never()).save(any(SysUser.class));
    ArgumentCaptor<TenantMember> saved = ArgumentCaptor.forClass(TenantMember.class);
    verify(members).save(saved.capture());
    assertEquals(USER_ID, saved.getValue().getUserId(), "member 行挂到既有 user 上");
  }

  @Test
  void duplicateMember_conflicts409AlreadyMember() {
    TenantMemberRepository members = mock(TenantMemberRepository.class);
    TenantMemberRoleRepository memberRoles = mock(TenantMemberRoleRepository.class);
    SysUserRepository users = mock(SysUserRepository.class);
    SysRoleRepository sysRoles = mock(SysRoleRepository.class);
    SysUser existing = new SysUser();
    existing.setId(USER_ID);
    when(users.findTop2ByUsernameOrEmail(any(), any())).thenReturn(List.of(existing));
    TenantMember member = new TenantMember();
    member.setUserId(USER_ID);
    when(members.findByTenantIdAndUserId(any(UUID.class), any(UUID.class)))
        .thenReturn(Optional.of(member));
    TenantMembersController c = ctrl(members, users, memberRoles, sysRoles);

    ConflictException e =
        assertThrows(
            ConflictException.class,
            () ->
                c.tenantMembersCreateTenantUser(
                    TENANT, body("bob", "bob@contract-test.io", "dev-password-123")));
    assertEquals("ALREADY_MEMBER", e.getCode(), "在册成员重复 POST → 409 ALREADY_MEMBER");
  }

  @Test
  void usernameAndEmailOfDifferentUsers_conflicts409UserConflict() {
    TenantMemberRepository members = mock(TenantMemberRepository.class);
    TenantMemberRoleRepository memberRoles = mock(TenantMemberRoleRepository.class);
    SysUserRepository users = mock(SysUserRepository.class);
    SysRoleRepository sysRoles = mock(SysRoleRepository.class);
    SysUser u1 = new SysUser();
    u1.setId(USER_ID);
    SysUser u2 = new SysUser();
    u2.setId(UUID.fromString("33333333-3333-3333-3333-333333333333"));
    when(users.findTop2ByUsernameOrEmail(any(), any())).thenReturn(List.of(u1, u2));
    TenantMembersController c = ctrl(members, users, memberRoles, sysRoles);

    ConflictException e =
        assertThrows(
            ConflictException.class,
            () ->
                c.tenantMembersCreateTenantUser(
                    TENANT, body("bob", "alice@contract-test.io", "dev-password-123")));
    assertEquals("USER_CONFLICT", e.getCode(), "username/email 分属不同用户 → 409 不猜");
  }

  @Test
  void noMatchWithoutPassword_badRequest400() {
    TenantMemberRepository members = mock(TenantMemberRepository.class);
    TenantMemberRoleRepository memberRoles = mock(TenantMemberRoleRepository.class);
    SysUserRepository users = mock(SysUserRepository.class);
    SysRoleRepository sysRoles = mock(SysRoleRepository.class);
    when(users.findTop2ByUsernameOrEmail(any(), any())).thenReturn(List.of());
    TenantMembersController c = ctrl(members, users, memberRoles, sysRoles);

    IllegalArgumentException e =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                c.tenantMembersCreateTenantUser(
                    TENANT, body("ghost", "ghost@contract-test.io", null)));
    assertEquals("password is required when creating a new user", e.getMessage());
  }
}
