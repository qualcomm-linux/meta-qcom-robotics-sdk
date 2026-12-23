# Stage the QNN SampleApp helper headers (QnnTypeMacros.hpp and
# WrapperUtils/QnnWrapperUtils.hpp) that the QNN node of qcnode includes,
# see recipes-rideware/qcnode/qcnode_%.bbappend. They are header-only and
# depend only on the QNN API headers. Being under ${includedir} they only go
# to ${PN}-dev and the recipe sysroot, so images are unaffected.
QAIRT_SAMPLEAPP_SRC = "examples/QNN/SampleApp/SampleApp/src"
QAIRT_SAMPLEAPP_INCDIR = "${includedir}/qairt-sdk/${QAIRT_SAMPLEAPP_SRC}"

do_install:append() {
    install -d ${D}${QAIRT_SAMPLEAPP_INCDIR}/WrapperUtils
    install -m 0644 ${S}/${QAIRT_SAMPLEAPP_SRC}/QnnTypeMacros.hpp \
        ${D}${QAIRT_SAMPLEAPP_INCDIR}/
    install -m 0644 ${S}/${QAIRT_SAMPLEAPP_SRC}/WrapperUtils/QnnWrapperUtils.hpp \
        ${D}${QAIRT_SAMPLEAPP_INCDIR}/WrapperUtils/
}

# The base recipe rewrites DT_NEEDED libcdsprpc.so -> libcdsprpc.so.1 to match
# the fastrpc of meta-qcom. The auto fastrpc exports the unversioned SONAME
# libcdsprpc.so, so the rewrite leaves libs such as
# libhta_hexagon_runtime_snpe.so with an unresolved dependency and
# do_package_qa fails with file-rdeps. Keep the original DT_NEEDED.
do_patch_qairt_needed_soname[noexec] = "1"
