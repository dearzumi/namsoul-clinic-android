import pathlib

root = pathlib.Path(__file__).resolve().parents[1]
out = root / "app" / "src" / "main" / "res" / "values-ko" / "strings.xml"
out.parent.mkdir(parents=True, exist_ok=True)
lines = [
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>",
    "<resources>",
    "    <string name=\"app_name\">" + "\uB0A8\uC11C\uC6B8\uB0B4\uACFC" + "</string>",
    "    <string name=\"home\">" + "\uCC98\uC74C\uC73C\uB85C" + "</string>",
    "    <string name=\"refresh\">" + "\uC0C8\uB85C\uACE0\uCE68" + "</string>",
    "    <string name=\"text_larger\">" + "\uAE00\uC790 \uD06C\uAC8C" + "</string>",
    "    <string name=\"text_smaller\">" + "\uAE00\uC790 \uC791\uAC8C" + "</string>",
    "    <string name=\"error_title\">" + "\uD398\uC774\uC9C0\uB97C \uBD88\uB7EC\uC62C \uC218 \uC5C6\uC2B5\uB2C8\uB2E4" + "</string>",
    "    <string name=\"error_title_ssl\">" + "\uBCF4\uC548 \uC5F0\uACB0 \uBB38\uC81C" + "</string>",
    "    <string name=\"error_message\">" + "\uC778\uD130\uB137 \uC5F0\uACB0\uC744 \uD655\uC778\uD55C \uB4DC\uB9AC \uC544\uB798\uC5D0\uC11C \uB2E4\uC2DC \uC2DC\uB3C4\uD574 \uC8FC\uC138\uC694." + "</string>",
    "    <string name=\"ssl_error_message\">" + "\uBCF4\uC548 \uC5F0\uACB0\uC744 \uD655\uC778\uD560 \uC218 \uC5C6\uC5B4 \uC548\uC804\uC744 \uC704\uD574 \uB85C\uB529\uC744 \uC911\uB2E8\uD588\uC2B5\uB2C8\uB2E4. \uC99D\uC0C1\uC774 \uACC4\uC18D\uB418\uBA74 \uB0B4\uC6D0\uD558\uC5EC \uBB38\uC758\uD574 \uC8FC\uC138\uC694." + "</string>",
    "    <string name=\"retry\">" + "\uB2E4\uC2DC \uC2DC\uB3C4" + "</string>",
    "    <string name=\"text_zoom_percent\">" + "\uAE00\uC790 \uD06C\uAE30: %1$d%%" + "</string>",
    "    <string name=\"share_app\">" + "\uACF5\uC720" + "</string>",
    "    <string name=\"privacy_policy\">" + "\uAC1C\uC778\uC815\uBCF4 \uCC98\uB9AC\uBC29\uCE68 (\uC6F9)" + "</string>",
    "    <string name=\"about_app\">" + "\uC571 \uC815\uBCF4" + "</string>",
    "    <string name=\"about_message_fmt\">" + "\uBC84\uC804 %1$s\\n\\n\uBCF8 \uC571\uC740 \uB0A8\uC11C\uC6B8\uB0B4\uACFC \uACF5\uC2DD \uC6F9\uC0AC\uC774\uD2B8\uB97C \uBCF4\uC548 \uBDF0\uC5B4\uB85C \uD45C\uC2DC\uD569\uB2C8\uB2E4. \uC9C4\uB8CC\u00B7\uC548\uB0B4 \uB0B4\uC6A9\uC740 \uBCD1\uC6D0 \uC6F9\uC0AC\uC774\uD2B8\uC5D0 \uAC8C\uC2DC\uB41C \uB0B4\uC6A9\uC774 \uAE30\uC900\uC785\uB2C8\uB2E4." + "</string>",
    "    <string name=\"about_open_portal\">" + "\uC6F9\uC0AC\uC774\uD2B8 \uC5F4\uAE30" + "</string>",
    "    <string name=\"share_body\">" + "\uB0A8\uC11C\uC6B8\uB0B4\uACFC \uACF5\uC2DD \uC548\uB0B4: %1$s" + "</string>",
    "    <string name=\"download_continue_in_browser\">" + "\uBCF4\uC548 \uBE0C\uB77C\uC6B0\uC800 \uD654\uBA74\uC5D0\uC11C \uB2E4\uC6B4\uB85C\uB4DC\uB97C \uC9C4\uD589\uD569\uB2C8\uB2E4\u2026" + "</string>",
    "</resources>",
    "",
]
out.write_text("\n".join(lines), encoding="utf-8")
print("Wrote", out)

