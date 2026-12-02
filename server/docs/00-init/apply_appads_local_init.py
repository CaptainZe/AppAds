#!/usr/bin/env python3
"""Apply AppAds local init from appads-local-intake.txt conventions.

Default: --dry-run (print planned changes, no write).
Writes UTF-8 without BOM.

See README.md / appads-local-intake.txt.
"""
from __future__ import annotations

import argparse
import re
import secrets
import string
import sys
from collections.abc import Callable
from pathlib import Path

HERE = Path(__file__).resolve().parent
# .../server/docs/00-init → parents[0]=docs, parents[1]=server, parents[2]=AppAds
SERVER_ROOT = HERE.parents[1]
WORKSPACE_ROOT = HERE.parents[2]
ADMIN_UI = WORKSPACE_ROOT / "admin-ui"

UTF8 = "utf-8"

# --- target values (aligned with appads-local-intake.txt) ---
NEW = {
    "group_id": "com.igg.appads",
    "parent_artifact": "appads-boot",
    "parent_desc": "AppAds",
    "igg_name": "appads-admin",
    "key_prefix": "ads_",
    "db_name_local": "video_downloader_bak",  # debug / dev
    "db_name_prod": "app_ads",  # outer when ready
    "admin_port": "8181",
    "api_port": "8180",
    "push_port": "8182",
    "ui_port": "99",
    "ui_title": "AppAds",
    "ui_pkg_name": "appads-admin-ui",
    "ui_pkg_desc": "AppAds 管理端",
    "api_proxy": "http://127.0.0.1:8180",
    "ui_base_url": "http://127.0.0.1:8181",
    "gcs_change_me": "CHANGE_ME",
    "storage_domain": "https://storage.googleapis.com/CHANGE_ME",
    "cdn_domain": "https://CHANGE_ME",
}

OLD = {
    "group_id": "com.igg.keepclean",
    "parent_artifact": "keepclean-boot",
    "parent_desc": "KeepClean 清理",
    "igg_name": "keepclean-admin",
    "key_prefix": "kc_",
    "db_name": "clean",
    "admin_port": "8023",
    "api_port": "8020",
    "push_port": "8022",
    "ui_port": "97",
    "ui_title": "清理",
    "ui_pkg_name": "keepclean-admin-ui",
    "ui_pkg_desc": "KeepClean 清理 管理端",
    "api_proxy_debug": "http://127.0.0.1:8020",
    "ui_base_url": "http://127.0.0.1:8023",
    "nlb_token": "KczM9ef5dMhdIxaV",
    "storage_domain": "https://storage.googleapis.com/keep-clean-gcs",
    "cdn_domain": "https://kc2-static.imaguse.com",
    "gcs_bucket": "keep-clean-gcs",
    "gcs_agent": "https://kc2-static.imaguse.com",
}


def gen_nlb_token(length: int = 16) -> str:
    alphabet = string.ascii_letters + string.digits
    return "".join(secrets.choice(alphabet) for _ in range(length))


def read_text(path: Path) -> str:
    raw = path.read_bytes()
    if raw.startswith(b"\xef\xbb\xbf"):
        raw = raw[3:]
    return raw.decode(UTF8)


def write_text(path: Path, text: str, apply: bool) -> None:
    data = text.encode(UTF8)  # no BOM
    if not apply:
        return
    path.write_bytes(data)


def replace_all(text: str, pairs: list[tuple[str, str]]) -> tuple[str, list[str]]:
    hits: list[str] = []
    out = text
    for old, new in pairs:
        if old and old in out:
            count = out.count(old)
            out = out.replace(old, new)
            hits.append(f"  replace {old!r} -> {new!r} (x{count})")
    return out, hits


def iter_poms() -> list[Path]:
    return sorted(SERVER_ROOT.rglob("pom.xml"))


def patch_file(
    path: Path,
    pairs: list[tuple[str, str]],
    apply: bool,
    extra: Callable[[str], tuple[str, list[str]]] | None = None,
) -> list[str]:
    if not path.is_file():
        return [f"SKIP missing: {path}"]
    text = read_text(path)
    new_text, hits = replace_all(text, pairs)
    notes: list[str] = []
    if extra:
        new_text, extra_notes = extra(new_text)
        notes.extend(extra_notes)
    if new_text == text and not notes:
        return []
    rel = path.relative_to(WORKSPACE_ROOT) if path.is_relative_to(WORKSPACE_ROOT) else path
    lines = [f"{'[APPLY]' if apply else '[DRY]'} {rel}"]
    lines.extend(hits)
    lines.extend(notes)
    if new_text != text:
        write_text(path, new_text, apply)
    return lines


def patch_prod_yml(text: str) -> tuple[str, list[str]]:
    """Placeholder prod middleware / GCS / IC; keep structure."""
    notes: list[str] = []
    out = text

    # MySQL host/user/pass → CHANGE_ME (keep db name already replaced to app_ads for prod)
    out2, n = re.subn(
        r"jdbc:mysql://[^?/]+/",
        "jdbc:mysql://CHANGE_ME:3306/",
        out,
        count=1,
    )
    if n:
        notes.append("  prod MySQL host -> CHANGE_ME:3306")
        out = out2
    out2, n = re.subn(
        r"(?m)^(\s+username:\s*).+$",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod MySQL username -> CHANGE_ME")
        out = out2
    # password line under master (first password after username often)
    out2, n = re.subn(
        r"(?m)^(\s+password:\s*).+$",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod MySQL password -> CHANGE_ME")
        out = out2

    # Redis ip/password blocks (all four)
    out2, n = re.subn(r"(?m)^(\s+ip:\s*)\S+", r"\1CHANGE_ME", out)
    if n:
        notes.append(f"  prod redis ip -> CHANGE_ME (x{n})")
        out = out2
    out2, n = re.subn(
        r"(?m)^(\s+password:\s*)['\"]?[^'\n]+['\"]?\s*$",
        r"\1CHANGE_ME",
        out,
    )
    # May have already changed MySQL password; remaining redis ones also CHANGE_ME is ok
    if n:
        notes.append(f"  password lines -> CHANGE_ME (x{n}, incl. redis)")
        out = out2

    out2, n = re.subn(
        r"(?m)^(\s+address:\s*)\S+",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod ES address -> CHANGE_ME")
        out = out2
    out2, n = re.subn(
        r"(?m)^(easy-es:[\s\S]*?username:\s*)\S+",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod ES username -> CHANGE_ME")
        out = out2
    out2, n = re.subn(
        r"(?m)^(easy-es:[\s\S]*?password:\s*)['\"]?[^'\n]+['\"]?",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod ES password -> CHANGE_ME")
        out = out2

    # GCS
    for key, val in [
        ("agent-domain", NEW["gcs_change_me"]),
        ("private-agent-domain", NEW["gcs_change_me"]),
        ("default-bucket", NEW["gcs_change_me"]),
        ("private-bucket", NEW["gcs_change_me"]),
    ]:
        out2, n = re.subn(
            rf"(?m)^(\s+{key}:\s*)\S+",
            rf"\1{val}",
            out,
        )
        if n:
            notes.append(f"  gcs {key} -> {val}")
            out = out2

    # IC
    out2, n = re.subn(r"(?m)^(\s+project-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.project-id -> UNUSED")
        out = out2
    out2, n = re.subn(r"(?m)^(\s+user-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.user-id -> UNUSED")
        out = out2
    out2, n = re.subn(r"(?m)^(\s+room-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.room-id -> UNUSED")
        out = out2

    # api-proxy in admin prod
    out2, n = re.subn(
        r"(?m)^(api-proxy:[\s\S]*?base-url:\s*)\S+",
        r"\1CHANGE_ME",
        out,
        count=1,
    )
    if n:
        notes.append("  prod api-proxy.base-url -> CHANGE_ME")
        out = out2

    return out, notes


def patch_debug_dev_ic(text: str) -> tuple[str, list[str]]:
    notes: list[str] = []
    out = text
    out2, n = re.subn(r"(?m)^(\s+project-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.project-id -> UNUSED")
        out = out2
    out2, n = re.subn(r"(?m)^(\s+user-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.user-id -> UNUSED")
        out = out2
    out2, n = re.subn(r"(?m)^(\s+room-id:\s*)\S+", r"\1UNUSED", out)
    if n:
        notes.append("  ic.room-id -> UNUSED")
        out = out2
    # GCS domains/buckets for local → CHANGE_ME (path common_dev kept)
    for key in ("agent-domain", "private-agent-domain", "default-bucket", "private-bucket"):
        out2, n = re.subn(
            rf"(?m)^(\s+{key}:\s*)\S+",
            rf"\1{NEW['gcs_change_me']}",
            out,
        )
        if n:
            notes.append(f"  gcs {key} -> CHANGE_ME")
            out = out2
    return out, notes


def patch_ic_message_utils(text: str) -> tuple[str, list[str]]:
    marker = "AppAds: IC disabled"
    if marker in text:
        return text, ["  ICMessageUtils already patched"]

    # Short-circuit private send() to log only
    old_send = """    private void send(String roomId, List<String> atList, String content) {
        String msgMd5 = DigestUtil.md5Hex(content);
        String icLockKey = String.format(CacheConstants.LOCK_KEY_IC_MESSAGE, msgMd5);
        RBucket<Object> bucket = redissonClient.getBucket(icLockKey);
        if (!bucket.setIfAbsent(msgMd5, Duration.ofMinutes(5))) {
            return; // 相同内容告警，5分钟只会告警1次
        }
        String prefix = "[正式服]";
        if (EnvUtils.isNotProd()) {
            prefix = "[测试服]";
        }
        if (StrUtil.isBlank(roomId)) {
            roomId = icProperties.getRoomId();
        }
        // 获取当前主机 ip
        String localIp = IPUtils.getLocalHostIp();
        if (StrUtil.isNotBlank(localIp)) {
            prefix += localIp.trim();
        }
        content = prefix + " : \\n [" + icProperties.getProjectId() + "] " + content;
        ICMessageUtils.sendMessage(roomId, atList, content);
    }"""

    new_send = """    private void send(String roomId, List<String> atList, String content) {
        // AppAds: IC disabled — log only (no IcMsgSendUtil)
        log.warn("[IC-disabled] roomId={} atList={} content={}", roomId, atList, content);
    }"""

    if old_send not in text:
        # Fallback: replace method body more loosely
        pattern = re.compile(
            r"private void send\(String roomId, List<String> atList, String content\) \{.*?\n    \}",
            re.DOTALL,
        )
        m = pattern.search(text)
        if not m:
            return text, ["  WARN: could not locate send(); patch IC manually"]
        text = pattern.sub(new_send.strip(), text, count=1)
        return text, ["  ICMessageUtils.send() -> log.warn (regex)"]

    return text.replace(old_send, new_send), ["  ICMessageUtils.send() -> log.warn"]


def main() -> int:
    ap = argparse.ArgumentParser(description="AppAds local init apply/dry-run")
    mode = ap.add_mutually_exclusive_group(required=True)
    mode.add_argument("--dry-run", action="store_true", help="print only")
    mode.add_argument("--apply", action="store_true", help="write UTF-8 no BOM")
    ap.add_argument("--skip-ic", action="store_true", help="do not patch ICMessageUtils")
    ap.add_argument("--nlb-token", default="", help="override generated NLB token")
    args = ap.parse_args()
    apply = bool(args.apply)

    nlb = args.nlb_token.strip() or gen_nlb_token()
    report: list[str] = []
    report.append(f"SERVER_ROOT={SERVER_ROOT}")
    report.append(f"ADMIN_UI={ADMIN_UI}")
    report.append(f"mode={'APPLY' if apply else 'DRY-RUN'}")
    report.append(f"NLB_TOKEN={nlb}")
    report.append("")

    # --- pom.xml ---
    pom_pairs = [
        (OLD["group_id"], NEW["group_id"]),
        (OLD["parent_artifact"], NEW["parent_artifact"]),
        (f"<description>{OLD['parent_desc']}</description>", f"<description>{NEW['parent_desc']}</description>"),
        (f"<name>{OLD['parent_artifact']}</name>", f"<name>{NEW['parent_artifact']}</name>"),
    ]
    for pom in iter_poms():
        # skip target/ flattened
        if "target" in pom.parts:
            continue
        report.extend(patch_file(pom, pom_pairs, apply))

    # --- debug/dev yml: ports, db, key-prefix, api-proxy ---
    yml_modules = ("igg-admin", "igg-api", "igg-push")

    for mod in yml_modules:
        for profile in ("debug", "dev"):
            path = SERVER_ROOT / mod / "src" / "main" / "resources" / f"application-{profile}.yml"
            # Module-specific port pairs to avoid cross-replace
            pairs = [
                (f"/clean?", f"/{NEW['db_name_local']}?"),
                (f"key-prefix: {OLD['key_prefix']}", f"key-prefix: {NEW['key_prefix']}"),
                (OLD["api_proxy_debug"], NEW["api_proxy"]),
            ]
            if mod == "igg-admin":
                pairs.append((f"port: {OLD['admin_port']}", f"port: {NEW['admin_port']}"))
            elif mod == "igg-api":
                pairs.append((f"port: {OLD['api_port']}", f"port: {NEW['api_port']}"))
            else:
                pairs.append((f"port: {OLD['push_port']}", f"port: {NEW['push_port']}"))
            report.extend(patch_file(path, pairs, apply, extra=patch_debug_dev_ic))

        # application.yml default port
        app_yml = SERVER_ROOT / mod / "src" / "main" / "resources" / "application.yml"
        if mod == "igg-admin":
            pairs = [
                (f"name: {OLD['igg_name']}", f"name: {NEW['igg_name']}"),
            ]
        elif mod == "igg-api":
            pairs = [(f"port: {OLD['api_port']}", f"port: {NEW['api_port']}")]
        else:
            pairs = [(f"port: {OLD['push_port']}", f"port: {NEW['push_port']}")]
        report.extend(patch_file(app_yml, pairs, apply))

        # prod：库名 app_ads；中间件/GCS/IC → CHANGE_ME
        prod = SERVER_ROOT / mod / "src" / "main" / "resources" / "application-prod.yml"
        prod_pairs = [
            (f"/clean?", f"/{NEW['db_name_prod']}?"),
            (f"key-prefix: {OLD['key_prefix']}", f"key-prefix: {NEW['key_prefix']}"),
        ]
        report.extend(patch_file(prod, prod_pairs, apply, extra=patch_prod_yml))

    # --- constants ---
    constants = (
        SERVER_ROOT
        / "igg-common"
        / "igg-common-core"
        / "src"
        / "main"
        / "java"
        / "com"
        / "igg"
        / "common"
        / "core"
        / "constant"
        / "Constants.java"
    )
    report.extend(
        patch_file(
            constants,
            [(f'PROJECT_PREFIX = "{OLD["key_prefix"]}"', f'PROJECT_PREFIX = "{NEW["key_prefix"]}"')],
            apply,
        )
    )
    base_const = constants.parent / "BaseConstant.java"
    report.extend(
        patch_file(
            base_const,
            [
                (OLD["storage_domain"], NEW["storage_domain"]),
                (OLD["cdn_domain"], NEW["cdn_domain"]),
            ],
            apply,
        )
    )

    # --- NLB ---
    for nlb_path in [
        SERVER_ROOT / "igg-api" / "src" / "main" / "java" / "com" / "igg" / "api" / "controller" / "sys" / "NlbController.java",
        SERVER_ROOT / "igg-push" / "src" / "main" / "java" / "com" / "igg" / "push" / "controller" / "NlbController.java",
    ]:
        report.extend(
            patch_file(
                nlb_path,
                [(f'NLB_TOKEN = "{OLD["nlb_token"]}"', f'NLB_TOKEN = "{nlb}"')],
                apply,
            )
        )

    # --- admin-ui ---
    pkg = ADMIN_UI / "package.json"
    report.extend(
        patch_file(
            pkg,
            [
                (OLD["ui_pkg_name"], NEW["ui_pkg_name"]),
                (OLD["ui_pkg_desc"], NEW["ui_pkg_desc"]),
            ],
            apply,
        )
    )
    for env_name in (".env.development", ".env.production"):
        env_path = ADMIN_UI / env_name
        report.extend(
            patch_file(
                env_path,
                [
                    (f"VITE_APP_TITLE = {OLD['ui_title']}", f"VITE_APP_TITLE = {NEW['ui_title']}"),
                    (f"VITE_APP_PORT = {OLD['ui_port']}", f"VITE_APP_PORT = {NEW['ui_port']}"),
                    (OLD["ui_base_url"], NEW["ui_base_url"]),
                ],
                apply,
            )
        )

    # --- IC ---
    if not args.skip_ic:
        ic_path = (
            SERVER_ROOT
            / "igg-common"
            / "igg-common-redis"
            / "src"
            / "main"
            / "java"
            / "com"
            / "igg"
            / "redis"
            / "utils"
            / "ICMessageUtils.java"
        )
        report.extend(patch_file(ic_path, [], apply, extra=patch_ic_message_utils))

    report.append("")
    report.append("=== 待补清单（人工）===")
    report.append("- 本机确认库 video_downloader_bak，按需导入 01-project-init/sql")
    report.append("- 外网库名日后 app_ads；IP / MySQL / Redis / ES / 域名 / 端口")
    report.append("- GCS bucket / CDN / BaseConstant 占位 CHANGE_ME")
    report.append("- Git URL；推送凭证；可选同步 local-setup.md 端口说明")
    report.append("- 内网 bootstrap / Jenkins：跳过")
    if apply:
        report.append("")
        report.append(f"已写入。请保存 NLB_TOKEN: {nlb}")
    else:
        report.append("")
        report.append("dry-run 完成；确认后执行: python apply_appads_local_init.py --apply")

    print("\n".join(report))
    return 0


if __name__ == "__main__":
    # Python 3.9 compat: Path.is_relative_to may be missing
    if not hasattr(Path, "is_relative_to"):
        def _is_relative_to(self: Path, other: Path) -> bool:
            try:
                self.relative_to(other)
                return True
            except ValueError:
                return False

        Path.is_relative_to = _is_relative_to  # type: ignore[attr-defined]

    sys.exit(main())
