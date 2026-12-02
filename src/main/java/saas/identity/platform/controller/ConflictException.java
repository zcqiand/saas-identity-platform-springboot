package saas.identity.platform.controller;

/** 家族 409 冲突契约（错误信封 {code,message}）：code 随异常携带（ALREADY_MEMBER / USER_CONFLICT）。 */
public class ConflictException extends RuntimeException {

  private final String code;

  public ConflictException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
