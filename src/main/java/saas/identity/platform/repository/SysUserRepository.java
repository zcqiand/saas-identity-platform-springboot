package saas.identity.platform.repository;

// @impl M00.F02.I03 — book anchor (xr-know-007)

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import saas.identity.platform.entity.Generated.SysUser;

public interface SysUserRepository extends JpaRepository<SysUser, UUID> {
  Optional<SysUser> findByUsername(String username);

  Optional<SysUser> findByEmail(String email);

  /** 批 16「重建即复用」（M00.F02.I02）：username/email 精确命中既有用户，最多两行（同用户双命中合一； 分属两用户 = USER_CONFLICT 语义面）。 */
  List<SysUser> findTop2ByUsernameOrEmail(String username, String email);

  /**
   * 批 18 平台级模糊搜索（M01.F05.I01）：username/email contains 大小写不敏感，Page 信封由调用方拼 （家族排序约定 created_at DESC +
   * id ASC tiebreak 由 Pageable 传入）。
   */
  Page<SysUser> findByUsernameIgnoreCaseContainingOrEmailIgnoreCaseContaining(
      String username, String email, Pageable pageable);
}
