package saas.identity.platform.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import saas.identity.platform.entity.Generated.SysUser;
import saas.identity.platform.repository.SysUserRepository;
import saas.identity.shared.api.AdminUsersApi;
import saas.identity.shared.dto.AdminUsersListSysUsers200Response;
import saas.identity.shared.dto.SysUserStatus;

/**
 * M01.F05.I01 平台级用户模糊搜索（批 18，2026-11-05 人裁「搜索选人」）。
 *
 * <p>query contains 大小写不敏感匹配 username/email，缺省列全量；家族排序约定 created_at DESC + id ASC
 * tiebreak（TenantMembersControllerSortTest 同款）；契约 SysUser 无 password 字段。
 */
@RestController
@Transactional
public class AdminUsersController implements AdminUsersApi {

  private final SysUserRepository users;

  public AdminUsersController(SysUserRepository users) {
    this.users = users;
  }

  @Override
  public ResponseEntity<AdminUsersListSysUsers200Response> adminUsersListSysUsers(
      String query, Integer page, Integer pageSize) {
    int p = page == null ? 0 : Math.max(0, page);
    int ps = pageSize == null ? 20 : Math.min(100, Math.max(1, pageSize));
    Sort sort = Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"));
    PageRequest pageable = PageRequest.of(p, ps, sort);
    Page<SysUser> pg =
        (query == null || query.isBlank())
            ? users.findAll(pageable)
            : users.findByUsernameIgnoreCaseContainingOrEmailIgnoreCaseContaining(
                query, query, pageable);
    List<saas.identity.shared.dto.SysUser> items =
        pg.getContent().stream().map(this::toDto).toList();
    AdminUsersListSysUsers200Response resp = new AdminUsersListSysUsers200Response();
    resp.setItems(items);
    resp.setTotal(pg.getTotalElements());
    resp.setPage(p);
    resp.setPageSize(ps);
    return ResponseEntity.ok(resp);
  }

  /** 契约 SysUser 无 password 字段——凭据不外泄。 */
  private saas.identity.shared.dto.SysUser toDto(SysUser u) {
    saas.identity.shared.dto.SysUser d = new saas.identity.shared.dto.SysUser();
    d.setId(u.getId());
    d.setUsername(u.getUsername());
    d.setEmail(u.getEmail());
    d.setMobile(u.getMobile());
    d.setStatus(toApiStatus(u.getStatus()));
    d.setFailedAttempts(u.getFailedAttempts());
    d.setLockedUntil(u.getLockedUntil());
    d.setCreatedAt(u.getCreatedAt());
    d.setUpdatedAt(u.getUpdatedAt());
    return d;
  }

  private static SysUserStatus toApiStatus(Short db) {
    if (db == null) {
      return SysUserStatus.DISABLED;
    }
    return switch (db.intValue()) {
      case 1 -> SysUserStatus.ACTIVE;
      case 2 -> SysUserStatus.INVITED;
      default -> SysUserStatus.DISABLED;
    };
  }
}
