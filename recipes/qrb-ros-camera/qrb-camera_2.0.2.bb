inherit ros_distro_${ROS_DISTRO}
inherit ros_component
# The backends are plugins without a SONAME version: lib/camera/libcamera_backend_*.so
inherit ros_insane_dev_so
inherit pkgconfig cmake

DESCRIPTION = "QRB Camera library"
AUTHOR = "Dan Wang <danwa@qti.qualcomm.com>"
ROS_AUTHOR = "Dan Wang"
SECTION = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/${LICENSE};md5=550794465ba0ec5312d6919e203a55f9"

ROS_CN = "qrb_camera"
ROS_BPN = "qrb_camera"

# Default (qcom-robotics-distro: iq-8275-evk / iq-9075-evk / ventuno-q): the
# camera-service based build on the stable branch.
ROS_BUILD_DEPENDS = " \
    camera-service \
    glib-2.0 \
"
# Autonomy stack (sa8797-ride-sx, qcom-robotics-autonomy-distro): CameraManager
# with the QMMF / QCarCam backends, loaded at run time through plugin_discovery.
# The vendor SDK of each backend is pulled in by its PACKAGECONFIG entry below.
ROS_BUILD_DEPENDS:qcom-robotics-autonomy-distro = " \
    plugin-discovery \
    glib-2.0 \
"

ROS_BUILDTOOL_DEPENDS = " \
    ament-cmake-auto-native \
"

ROS_EXPORT_DEPENDS = " \
"
ROS_EXPORT_DEPENDS:qcom-robotics-autonomy-distro = " \
    plugin-discovery \
"

ROS_BUILDTOOL_EXPORT_DEPENDS = ""

ROS_EXEC_DEPENDS = " \
"
ROS_EXEC_DEPENDS:qcom-robotics-autonomy-distro = " \
    plugin-discovery \
"

ROS_TEST_DEPENDS = " \
    ament-lint-auto \
    ament-lint-common \
"

DEPENDS += "pkgconfig-native"

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS} ${ROS_TEST_DEPENDS}"

RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS}"

# Default distro: pinned stable branch + the camera update patch.
SRC_URI = "git://github.com/qualcomm-qrb-ros/qrb_ros_camera.git;protocol=https;branch=stable/2.0.2;subpath=qrb_camera \
           file://0001-patch-update-for-qrb_camera.patch"
SRCREV = "5f88780ea9ef7c5df3d1c08899bdb89fbecbfab8"
# Autonomy distro: the dev branch that carries the plugin_discovery backends.
SRC_URI:qcom-robotics-autonomy-distro = "git://github.com/qualcomm-qrb-ros/qrb_ros_camera.git;protocol=https;branch=dev/robot-iq10;subpath=qrb_camera"
SRCREV:qcom-robotics-autonomy-distro = "bfb0f83f9e4bcc950b89521e3516ac4380ff151b"
S = "${UNPACKDIR}/qrb_camera"

ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}

inherit robotics-package

# ---------------------------------------------------------------------------------------
# Backends (autonomy stack only). Inert on the default distro: PACKAGECONFIG is empty
# there, so no backend is compiled, the __anonymous below returns early, and this recipe
# behaves exactly like the camera-service build above.
#
# This recipe does not choose the backend used at run time: plugin_discovery does, from the
# platform configuration, a customer configuration in /etc/plugin_discovery/config.d/, or a
# manual choice (camera_backend:= / PLUGIN_DISCOVERY_BACKEND_CAMERA).
#
# What has to be decided at build time is only which backends are COMPILED, because each one
# links a vendor SDK. That is the PACKAGECONFIG below: ON for an enabled backend (a missing SDK
# fails the build), OFF otherwise (the SDK is not needed). The default is the backend of the
# platform this layer is for (QAM8797P: qcarcam); a platform or customer changes it without
# touching this recipe, e.g. in local.conf / distro / machine conf:
#   PACKAGECONFIG:pn-qrb-camera = "qcarcam qmmf"
# Adding a backend = one PACKAGECONFIG line + one QRB_CAMERA_BACKEND_RDEPENDS flag.
# ---------------------------------------------------------------------------------------
PACKAGECONFIG:qcom-robotics-autonomy-distro = "qcarcam"
PACKAGECONFIG[qmmf]    = "-DQRB_CAMERA_BACKEND_QMMF=ON,-DQRB_CAMERA_BACKEND_QMMF=OFF,camera-service"
PACKAGECONFIG[qcarcam] = "-DQRB_CAMERA_BACKEND_QCARCAM=ON,-DQRB_CAMERA_BACKEND_QCARCAM=OFF,camera-qcx"

# Runtime SDK of each backend.
QRB_CAMERA_BACKEND_RDEPENDS[qmmf]    = "camera-service"
QRB_CAMERA_BACKEND_RDEPENDS[qcarcam] = "camera-qcx"

# The unit test (fake backends) is for development hosts; not built here.
EXTRA_OECMAKE:append:qcom-robotics-autonomy-distro = " -DBUILD_TESTING=OFF"

# One package per backend, as on Ubuntu: ${PN}-backend-<name> holds the plugin
# (lib/camera/*.so) and its manifest (share/camera/plugins/*.plugin.yaml), both under the
# ROS prefix. robotics-package.bbclass resets PACKAGES to "${PN} ${PN}-dbg" in its anonymous
# function, so "PACKAGES =+" would be lost (and, with installed-vs-shipped skipped, the
# backend silently dropped); this anonymous function runs after it and adds them back.
# The enabled backends are recommended by ${PN}, so the image gets what was built; a
# backend that is not built gives an empty package, which is not created.
python __anonymous() {
    # Default distro: no backend compiled -> nothing to package. Returning here also
    # keeps the recipe free of any plugin_discovery-specific packaging off the auto stack.
    enabled = (d.getVar("PACKAGECONFIG") or "").split()
    if not enabled:
        return
    pn = d.getVar("PN")
    pkg_dest = (d.getVar("pkg_dest") or "").strip()
    # ament installs into the ROS prefix (/usr/ros/<distro>), not ${prefix}.
    libdir = d.getVar("ros_libdir")
    datadir = d.getVar("ros_datadir")
    for b in sorted((d.getVarFlags("QRB_CAMERA_BACKEND_RDEPENDS") or {}).keys()):
        if b not in enabled:
            continue
        pkg = "%s-backend-%s" % (pn, b)
        d.prependVar("PACKAGES", pkg + " ")
        files = ["%s/camera/libcamera_backend_%s.so" % (libdir, b),
                 "%s/camera/plugins/camera_backend_%s.plugin.yaml" % (datadir, b)]
        if pkg_dest:
            files += [pkg_dest + f for f in files]
        d.setVar("FILES:" + pkg, " ".join(files))
        d.setVar("RDEPENDS:" + pkg, "%s %s" % (pn, d.getVarFlag("QRB_CAMERA_BACKEND_RDEPENDS", b)))
        # A dlopen()ed plugin without a SONAME version (dev-so), under the ROS prefix rather
        # than ${libdir} (libdir; ros_opt_prefix.bbclass skips the same for ${PN}).
        d.appendVar("INSANE_SKIP:" + pkg, " dev-so libdir")
        d.appendVar("RRECOMMENDS:" + pn, " " + pkg)
}

# Which backends load comes from configuration. The platform one
# (/etc/plugin_discovery/platform.d/camera.config.yaml) is recommended, not required: a
# customer may leave it out (BAD_RECOMMENDATIONS) and use its own configuration or a manual
# choice instead.
RRECOMMENDS:${PN}:append:qcom-robotics-autonomy-distro = " plugin-discovery-platform-config"
