FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

OVERRIDES:append = ":${PREFERRED_PROVIDER_virtual/kernel}"

# Newer qcom kernels (linux-qcom-next 7.4, linux-qcom-es 7.3) need a newer
# lttng-modules than OE-Core's 2.14.7; use the upstream 2.16.0 release for them.
# Other kernels keep the PV provided by the OE-Core recipe.
PV:linux-qcom-next = "2.16.0"
PV:linux-qcom-es = "2.16.0"

# Checksums:
#   2.14.7: checksum from the underlying OE-Core recipe
#   2.16.0: checksum of the upstream lttng-modules 2.16.0 release tarball
SRC_URI[sha256sum] = "${@ \
    '854600604cdaaa66fc1711e564aff37d8dbba9bd1d3aaa94f12a561da845deb9' \
    if d.getVar('PREFERRED_PROVIDER_virtual/kernel') in ('linux-qcom-next', 'linux-qcom-es') \
    else \
    'fe304c31ad3e8f68a48f52b538ed2c1bf9b9fe62d8ee528ebc96d0a321287145'}"

# 2.16.0 sets the pipe_buf_operations ->try_steal op, removed on the 7.4 kernel
# (linux-qcom-next). The 7.3-es kernel still has try_steal, so the compat fix is
# scoped to linux-qcom-next only.
SRC_URI += "${@' file://0001-ringbuffer-splice-drop-removed-try_steal-op-on-7.4.patch' \
    if d.getVar('PREFERRED_PROVIDER_virtual/kernel') == 'linux-qcom-next' else ''}"