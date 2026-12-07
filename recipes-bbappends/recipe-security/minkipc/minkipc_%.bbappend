# Workaround for a meta-qcom packaging conflict exposed by the nord-rrd-open-fw
# machine. minkipc vendors OP-TEE optee_client 4.0.0 (see its SRC_URI) and
# installs that client's public headers (tee_client_api.h, pkcs11.h,
# pkcs11_ta.h) into ${includedir}. On nord-rrd-open-fw the meta-arm layer also
# builds the standalone optee-client (4.11.0), which ships the same headers, so
# do_populate_sdk fails with an RPM file conflict between minkipc-dev and
# optee-client-dev. Drop minkipc's duplicate copies on this machine and let the
# newer standalone optee-client own them.
#
# This is a local workaround; the proper fix belongs upstream in meta-qcom
# (minkipc should not export the vendored optee_client public headers). Remove
# this bbappend once that lands. Scoped to the machine because minkipc is
# tune-arched (armv8_6a) and only the open-fw machine pulls in optee-client.
do_install:append:nord-rrd-open-fw() {
    rm -f ${D}${includedir}/tee_client_api.h
    rm -f ${D}${includedir}/pkcs11.h
    rm -f ${D}${includedir}/pkcs11_ta.h
}
