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

QRB_FOLLOW_PATH_BRANCH = "stable/1.0.4"
QRB_FOLLOW_PATH_BRANCH:qcom-robotics-autonomy-distro = "dev/robot-iq10"

SRCREV = "f62e9f9a18a330240a4e2e5c9776f75861c9473b"
SRCREV:qcom-robotics-autonomy-distro = "8e1706dded3d1d475e1480ce0ab88298ba4842c5"

SRC_URI = "git://github.com/qualcomm-qrb-ros/qrb_ros_follow_path_service.git;protocol=https;branch=${QRB_FOLLOW_PATH_BRANCH}"
S = "${UNPACKDIR}/${BP}/qrb_follow_path_manager"

ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}

inherit robotics-package
