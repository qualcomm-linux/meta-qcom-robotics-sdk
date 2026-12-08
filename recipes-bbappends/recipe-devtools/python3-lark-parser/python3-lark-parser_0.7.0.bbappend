FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# meta-ros pins lark-parser 0.7.0, whose lark/utils.py does an unconditional
# "import sre_parse". Python 3.15 (pulled in by the meta-qcom master oe-core
# bump) removed that stdlib module, breaking every ROS 2 rosidl generator at
# do_compile. Patch lark to use the re._parser/re._constants aliases on
# Python 3.11+. Drop this bbappend once meta-ros ships lark >= 1.1.
SRC_URI += "file://0001-utils-use-re._parser-for-sre_parse-on-py3.11.patch"
