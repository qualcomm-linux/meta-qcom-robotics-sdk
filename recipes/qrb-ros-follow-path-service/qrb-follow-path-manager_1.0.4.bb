inherit ros_distro_${ROS_DISTRO}
inherit ros_component
inherit ros_insane_dev_so

DESCRIPTION = "QRB Follow Path Library"
AUTHOR           = "Xiaowei Zhang <xiaowz@qti.qualcomm.com>"
ROS_AUTHOR       = "Xiaowei Zhang"
SECTION          = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=86fcc2294062130b497ba0ffff9f82fc"

ROS_CN = "qrb_follow_path_manager"
ROS_BPN = "qrb_follow_path_manager"

ROS_BUILD_DEPENDS = " \
    libeigen \
    libtinyxml2 \
"

ROS_BUILDTOOL_DEPENDS = " \
    ament-cmake-auto-native \
"

ROS_EXEC_DEPENDS = " \
    libeigen \
    libtinyxml2 \
"

ROS_EXPORT_DEPENDS = " \
    libeigen \
    libtinyxml2 \
"

ROS_BUILDTOOL_EXPORT_DEPENDS = ""

NON_ROS_EXEC_DEPENDS = " \
"

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS}"

RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS} ${NON_ROS_EXEC_DEPENDS}"

# Eigen 5.0 (pulled in by the meta-oe bump in this update) dropped the legacy
# EIGEN3_INCLUDE_DIRS CMake variable that this package's CMakeLists still feeds to
# include_directories(); its Eigen3Config.cmake now only exports the Eigen3::Eigen
# target. The headers live under ${includedir}/eigen3, so supply the path
# explicitly until the source migrates to the Eigen3::Eigen target (cf. the
# simulation-sample-pick-and-place cmake-cleanup patch).
EXTRA_OECMAKE += "-DEIGEN3_INCLUDE_DIRS=${STAGING_INCDIR}/eigen3"

SRC_URI = "git://github.com/qualcomm-qrb-ros/qrb_ros_follow_path_service.git;protocol=https;branch=stable/1.0.4"
SRCREV = "f62e9f9a18a330240a4e2e5c9776f75861c9473b"
S = "${UNPACKDIR}/${BP}/qrb_follow_path_manager"

ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}

inherit robotics-package
