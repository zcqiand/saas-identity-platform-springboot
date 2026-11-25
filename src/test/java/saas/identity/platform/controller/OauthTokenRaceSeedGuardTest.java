package saas.identity.platform.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * 2026-11-25 人批（saas_dev 空库二度事件排查·同向风险收敛）：<a href="OauthTokenRaceTest.java">OauthTokenRaceTest</a>
 * 连真 PG（gate 注入 DATABASE_URL），@AfterEach 曾用 {@code deleteAll()} 清空目标库六表—— 种子行（sys_user b000…、tenant
 * 000…、oauth_client 1111…）被一并炸掉（2026-11-25 gate 实测把 saas_test 六表清零）。守卫钉死：该测试类禁用
 * deleteAll（全表清空形状），清理必须 按 own-rows（clientId / userId / tenantId 圈定自己种的行）。
 */
class OauthTokenRaceSeedGuardTest {

  @Test
  void raceTestMustNotDeleteAllRows() throws Exception {
    String src =
        Files.readString(
            Path.of("src/test/java/saas/identity/platform/controller/OauthTokenRaceTest.java"));
    assertFalse(
        src.contains("deleteAll("),
        "OauthTokenRaceTest 禁用 deleteAll()——会把目标库种子行一并清掉；"
            + "清理必须按 own-rows（findByClientId / deleteById 圈定本测试种的行）");
  }
}
