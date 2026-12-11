inherit allarch

SUMMARY = "plugin_discovery platform configuration (Qualcomm Linux)"
DESCRIPTION = "The platform tier of plugin_discovery: which backends to load on this machine. \
The root file system of Qualcomm Linux is read-only and an image is built for one machine, \
so the configuration is chosen here, at build time, and installed as \
/etc/plugin_discovery/platform.d/<domain>.config.yaml. platform-detect is not used."
AUTHOR = "Chaochen Liang <chalia@qti.qualcomm.com>"
HOMEPAGE = "https://github.com/qualcomm-qrb-ros/plugin_discovery"
SECTION = "devel"
LICENSE = "BSD-3-Clause-Clear"
LIC_FILES_CHKSUM = "file://LICENSE;md5=27bed425d409914cf1a2a322089c7558"

SRC_URI = "git://github.com/qualcomm-qrb-ros/plugin_discovery.git;protocol=https;branch=platform-config"
SRCREV = "c1b19c2d06294677a523926329a35f6866bd29ae"

# Candidates are <domain>/<machine>-<os>-<domain>.config.yaml; <machine> is the content of
# /sys/devices/soc0/machine of the device.
PD_MACHINE ?= "QAM8797P"
PD_OS = "QCLinux"
PD_DOMAINS ?= "camera"

do_install() {
    install -d ${D}${sysconfdir}/plugin_discovery/platform.d
    for domain in ${PD_DOMAINS}; do
        install -m 0644 ${S}/${domain}/${PD_MACHINE}-${PD_OS}-${domain}.config.yaml \
            ${D}${sysconfdir}/plugin_discovery/platform.d/${domain}.config.yaml
    done
}

FILES:${PN} = "${sysconfdir}/plugin_discovery"
RDEPENDS:${PN} = "plugin-discovery"
